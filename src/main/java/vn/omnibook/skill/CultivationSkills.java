package vn.omnibook.skill;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import vn.omnibook.OmniBookMod;
import vn.omnibook.data.CultivationSkillState;
import vn.omnibook.data.OmniBookState;
import vn.omnibook.data.OmniBookStateAccess;
import vn.omnibook.data.SkillSettings;
import vn.omnibook.data.TimeStopSync;
import vn.omnibook.item.HudPause;

/** Server-authoritative special skills: tick-level circular time stop and exact-distance space rifts. */
public final class CultivationSkills {
    private CultivationSkills() {}

    private static final int TIME_STOP_DURATION_TICKS = 20 * 20;
    /** 20 seconds active + 30 seconds cooldown after the effect ends. */
    private static final int TIME_STOP_COOLDOWN_TICKS = TIME_STOP_DURATION_TICKS + 30 * 20;
    private static final int TIME_STOP_POST_COOLDOWN_TICKS = 30 * 20;
    private static final int RIFT_DURATION_TICKS = 15 * 20;
    private static final int TRACKING_RADIUS = 50;
    private static final double TRACKING_RADIUS_SQR = TRACKING_RADIUS * TRACKING_RADIUS;

    private static final Map<UUID, TimeStop> TIME_STOPS = new HashMap<>();
    private static final Map<UUID, Rift> RIFTS = new HashMap<>();

    private record TimeStop(ServerLevel level, Vec3 center, int radius, long expiresAt) {}
    private record Rift(ServerLevel level, Vec3 center, Vec3 destination, Vec3 normal, long expiresAt) {}

    public static void register() {
        TimeStopSync.register();

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            ServerPlayer player = handler.getPlayer();
            clearTimeStop(player, true);
            RIFTS.remove(player.getUUID());
        });

        ServerLifecycleEvents.SERVER_STOPPING.register(CultivationSkills::clearAllTimeStops);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            TIME_STOPS.clear();
            RIFTS.clear();
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                tickPlayer(player);
            }
            tickTimeStopVisuals();
        });
    }

    private static SkillSettings settings(ServerPlayer player) {
        SkillSettings saved = player.getAttached(SkillSettings.TYPE);
        return saved == null ? SkillSettings.DEFAULT : saved;
    }

    private static boolean hasBook(ServerPlayer player) {
        return player.getOffhandItem().is(OmniBookMod.OMNI_BOOK);
    }

    private static void requireBook(ServerPlayer player) {
        HudPause.show(player, "§cHãy cầm Quyển Sách Toàn Năng ở tay trái.");
    }

    private static long seconds(long ticks) {
        return Math.max(0, (ticks + 19) / 20);
    }

    private static CultivationSkillState cultivationState(ServerPlayer player) {
        CultivationSkillState saved = player.getAttached(CultivationSkillState.TYPE);
        return saved == null ? CultivationSkillState.DEFAULT : saved;
    }

    private static boolean canStartTimedSkill(ServerPlayer player, String label,
                                              long activeUntil, long readyAt, long now) {
        if (now < activeUntil) {
            HudPause.show(player, "§e" + label + " đang hoạt động: " + seconds(activeUntil - now) + " giây.");
            return false;
        }
        if (now < readyAt) {
            HudPause.show(player, "§c" + label + " hồi chiêu: " + seconds(readyAt - now) + " giây.");
            return false;
        }
        return true;
    }

    /** Highlights living entities in a true 50-block sphere for 50 seconds. */
    public static void castTracking(ServerPlayer player) {
        if (!hasBook(player)) {
            requireBook(player);
            return;
        }
        long now = OmniBookStateAccess.now(player);
        CultivationSkillState state = cultivationState(player);
        if (!canStartTimedSkill(player, "Truy Vết", state.trackingEndsAt(), state.trackingReadyAt(), now)) return;

        player.setAttached(CultivationSkillState.TYPE, state.startTracking(now));
        HudPause.show(player, "§b✦ TRUY VẾT! §fHiển thị sinh vật trong hình cầu bán kính 50 block, kéo dài 50 giây. Hồi chiêu 20 giây sau khi kết thúc.");
    }

    /** Kills every non-player living entity in a 50-block sphere around the caster. */
    public static void castExecution(ServerPlayer player) {
        if (!hasBook(player)) {
            requireBook(player);
            return;
        }
        long now = OmniBookStateAccess.now(player);
        CultivationSkillState state = cultivationState(player);
        if (now < state.executionReadyAt()) {
            HudPause.show(player, "§cDiệt Sát hồi chiêu: " + seconds(state.executionReadyAt() - now) + " giây.");
            return;
        }

        ServerLevel level = (ServerLevel) player.level();
        Vec3 center = player.position();
        AABB searchBox = player.getBoundingBox().inflate(TRACKING_RADIUS);
        ArrayList<LivingEntity> targets = new ArrayList<>(level.getEntitiesOfClass(LivingEntity.class, searchBox,
                target -> target != player && !(target instanceof Player) && !(target instanceof ArmorStand) && target.isAlive()
                        && target.position().distanceToSqr(center) <= TRACKING_RADIUS_SQR));

        int killed = 0;
        for (LivingEntity target : targets) {
            if (!target.isRemoved() && target.isAlive()) {
                target.kill(level);
                killed++;
            }
        }
        player.setAttached(CultivationSkillState.TYPE, state.startExecution(now));
        HudPause.show(player, "§4✦ DIỆT SÁT! §fĐã tiêu diệt " + killed
                + " sinh vật trong hình cầu bán kính 50 block. Hồi chiêu 30 giây.");
    }

    /** Turns the caster invisible and protects them from hostile-mob attacks for 100 seconds. */
    public static void castStealth(ServerPlayer player) {
        if (!hasBook(player)) {
            requireBook(player);
            return;
        }
        long now = OmniBookStateAccess.now(player);
        CultivationSkillState state = cultivationState(player);
        if (!canStartTimedSkill(player, "Ẩn Thân", state.stealthEndsAt(), state.stealthReadyAt(), now)) return;

        player.setAttached(CultivationSkillState.TYPE, state.startStealth(now));
        player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 100 * 20, 0, false, false, true));
        HudPause.show(player, "§5✦ ẨN THÂN! §fTàng hình và miễn sát thương từ quái tấn công trong 100 giây. Hồi chiêu 50 giây sau khi kết thúc.");
    }

    /** Fully heals the player and clears harmful effects; harmful effects are also purged while active. */
    public static void castRestoration(ServerPlayer player) {
        if (!hasBook(player)) {
            requireBook(player);
            return;
        }
        long now = OmniBookStateAccess.now(player);
        CultivationSkillState state = cultivationState(player);
        if (!canStartTimedSkill(player, "Hồi Phục", state.restorationEndsAt(), state.restorationReadyAt(), now)) return;

        player.setHealth(player.getMaxHealth());
        removeHarmfulEffects(player);
        player.setAttached(CultivationSkillState.TYPE, state.startRestoration(now));
        HudPause.show(player, "§d✦ HỒI PHỤC! §fMáu đã hồi đầy, hiệu ứng xấu được thanh tẩy trong 200 giây. Hồi chiêu 50 giây sau khi kết thúc.");
    }

    private static void removeHarmfulEffects(ServerPlayer player) {
        for (MobEffectInstance effect : new ArrayList<>(player.getActiveEffects())) {
            if (effect.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
                player.removeEffect(effect.getEffect());
            }
        }
    }

    /** Starts a tick-level freeze. No entity AI, position, velocity or NBT fields are mutated. */
    public static void castTimeStop(ServerPlayer player) {
        if (!hasBook(player)) {
            requireBook(player);
            return;
        }

        long levelNow = player.level().getGameTime();
        UUID id = player.getUUID();
        TimeStop active = TIME_STOPS.get(id);
        if (active != null && active.level() == player.level() && levelNow < active.expiresAt()) {
            HudPause.show(player, "§bNgưng Đọng Thời Gian đang hoạt động: "
                    + seconds(active.expiresAt() - levelNow) + " giây.");
            return;
        }
        if (active != null) clearTimeStop(player, false);

        OmniBookState state = OmniBookStateAccess.get(player);
        long now = OmniBookStateAccess.now(player);
        long readyAt = state.timeStopReadyAt();
        if (now < readyAt) {
            HudPause.show(player, "§cNgưng Đọng Thời Gian hồi chiêu: "
                    + seconds(readyAt - now) + " giây.");
            return;
        }

        int radius = settings(player).timeStopRadius();
        Vec3 center = player.position();
        long expiresAt = levelNow + TIME_STOP_DURATION_TICKS;
        TIME_STOPS.put(id, new TimeStop((ServerLevel) player.level(), center, radius, expiresAt));
        player.setAttached(TimeStopSync.TYPE,
                TimeStopSync.active(center.x, center.y, center.z, radius, expiresAt));
        OmniBookStateAccess.set(player, state.withTimeStopReadyAt(now + TIME_STOP_COOLDOWN_TICKS));

        HudPause.show(player, "§b✦ NGƯNG ĐỌNG THỜI GIAN! §fBán kính " + radius
                + " block trong 20 giây. Hồi chiêu 30 giây sau khi kết thúc.");
    }

    public static String timeStopHud(ServerPlayer player) {
        long levelNow = player.level().getGameTime();
        TimeStop active = TIME_STOPS.get(player.getUUID());
        if (active != null && active.level() == player.level() && levelNow < active.expiresAt()) {
            return "§bĐÓNG BĂNG " + clock(active.expiresAt() - levelNow);
        }
        long readyAt = OmniBookStateAccess.get(player).timeStopReadyAt();
        long now = OmniBookStateAccess.now(player);
        if (now < readyAt) return "§cĐÓNG BĂNG CD " + clock(readyAt - now);
        return "";
    }

    public static String timeStopStatus(ServerPlayer player) {
        long levelNow = player.level().getGameTime();
        TimeStop active = TIME_STOPS.get(player.getUUID());
        if (active != null && active.level() == player.level() && levelNow < active.expiresAt()) {
            return "§aNgưng Đọng Thời Gian — đang hoạt động: "
                    + seconds(active.expiresAt() - levelNow) + " giây";
        }
        long now = OmniBookStateAccess.now(player);
        long readyAt = OmniBookStateAccess.get(player).timeStopReadyAt();
        if (now < readyAt) {
            return "§cNgưng Đọng Thời Gian — hồi chiêu: " + seconds(readyAt - now) + " giây";
        }
        return "§fNgưng Đọng Thời Gian — sẵn sàng";
    }

    private static String clock(long ticks) {
        long totalSeconds = seconds(ticks);
        return String.format(java.util.Locale.ROOT, "%02d:%02d", totalSeconds / 60L, totalSeconds % 60L);
    }

    public static void setTimeStopRadius(ServerPlayer player, int radius) {
        int clamped = Math.max(10, Math.min(50, radius));
        SkillSettings current = settings(player);
        player.setAttached(SkillSettings.TYPE, new SkillSettings(clamped, current.riftDistance()));
        HudPause.show(player, "§bBán kính ngưng đọng: " + clamped + " block.");
    }

    public static void setRiftDistance(ServerPlayer player, int distance) {
        int clamped = Math.max(1, Math.min(100, distance));
        SkillSettings current = settings(player);
        player.setAttached(SkillSettings.TYPE, new SkillSettings(current.timeStopRadius(), clamped));
        HudPause.show(player, "§aBlock đích của cổng: block thứ " + clamped + ".");
    }

    /** Opens a short-lived portal. The portal block is block 1; the exit is the Nth voxel along the horizontal look direction. */
    public static void castRift(ServerPlayer player) {
        if (!hasBook(player)) {
            requireBook(player);
            return;
        }

        Vec3 look = player.getLookAngle();
        Vec3 horizontal = new Vec3(look.x, 0.0, look.z);
        if (horizontal.lengthSqr() < 1.0E-6) {
            double yaw = Math.toRadians(player.getYRot());
            horizontal = new Vec3(-Math.sin(yaw), 0.0, Math.cos(yaw));
        } else {
            horizontal = horizontal.normalize();
        }

        int destinationBlock = settings(player).riftDistance();
        Vec3 normal = horizontal;
        // The portal's own block is counted as block 1. A voxel traversal chooses
        // the exact Nth block even when the player is looking diagonally.
        Vec3 portalBase = player.position().add(normal.scale(2.0));
        // No collision, ground, liquid, height-map or world-border validation by design.
        Vec3 destination = nthBlockAlongDirection(portalBase, normal, destinationBlock);
        Vec3 center = portalBase.add(0.0, player.getBbHeight() * 0.55, 0.0);
        long expires = player.level().getGameTime() + RIFT_DURATION_TICKS;
        RIFTS.put(player.getUUID(), new Rift((ServerLevel) player.level(), center, destination, normal, expires));
        HudPause.show(player, "§a✦ Cổng đã mở: điểm đến tại block thứ " + destinationBlock + ". Hãy bước qua!");
    }

    private static Vec3 nthBlockAlongDirection(Vec3 origin, Vec3 direction, int ordinal) {
        BlockPos start = BlockPos.containing(origin);
        int blockX = start.getX();
        int blockZ = start.getZ();
        if (ordinal <= 1) return new Vec3(blockX + 0.5, origin.y, blockZ + 0.5);

        int stepX = direction.x > 0.0 ? 1 : direction.x < 0.0 ? -1 : 0;
        int stepZ = direction.z > 0.0 ? 1 : direction.z < 0.0 ? -1 : 0;
        double tDeltaX = stepX == 0 ? Double.POSITIVE_INFINITY : 1.0 / Math.abs(direction.x);
        double tDeltaZ = stepZ == 0 ? Double.POSITIVE_INFINITY : 1.0 / Math.abs(direction.z);
        double tMaxX = stepX > 0 ? (blockX + 1.0 - origin.x) / direction.x
                : stepX < 0 ? (origin.x - blockX) / -direction.x : Double.POSITIVE_INFINITY;
        double tMaxZ = stepZ > 0 ? (blockZ + 1.0 - origin.z) / direction.z
                : stepZ < 0 ? (origin.z - blockZ) / -direction.z : Double.POSITIVE_INFINITY;

        for (int block = 1; block < ordinal; block++) {
            if (tMaxX < tMaxZ - 1.0E-9) {
                blockX += stepX;
                tMaxX += tDeltaX;
            } else if (tMaxZ < tMaxX - 1.0E-9) {
                blockZ += stepZ;
                tMaxZ += tDeltaZ;
            } else {
                // A perfect corner crossing enters the next diagonal block in one step.
                blockX += stepX;
                blockZ += stepZ;
                tMaxX += tDeltaX;
                tMaxZ += tDeltaZ;
            }
        }
        return new Vec3(blockX + 0.5, origin.y, blockZ + 0.5);
    }

    private static void tickPlayer(ServerPlayer player) {
        tickAdvancedSkills(player);
        UUID id = player.getUUID();
        long now = player.level().getGameTime();

        if (!player.isAlive() || !hasBook(player)) {
            clearTimeStop(player, true);
            RIFTS.remove(id);
            return;
        }

        TimeStop timeStop = TIME_STOPS.get(id);
        if (timeStop != null) {
            boolean dimensionChanged = player.level() != timeStop.level();
            boolean expired = timeStop.level().getGameTime() >= timeStop.expiresAt();
            if (dimensionChanged || expired) {
                clearTimeStop(player, dimensionChanged && !expired);
                if (expired) {
                    HudPause.show(player, "§7Ngưng Đọng Thời Gian kết thúc. Hồi chiêu còn 30 giây.");
                }
            }
        }

        Rift rift = RIFTS.get(id);
        if (rift == null) return;
        if (now > rift.expiresAt() || player.level() != rift.level()) {
            RIFTS.remove(id);
            return;
        }

        drawRift(rift);
        Vec3 position = player.position();
        Vec3 toGate = new Vec3(position.x - rift.center().x, 0.0, position.z - rift.center().z);
        if (toGate.lengthSqr() < 1.2
                && Math.abs(player.getY() + player.getBbHeight() * 0.5 - rift.center().y) < 1.5) {
            Vec3 origin = player.position();
            Vec3 destination = rift.destination();
            player.teleportTo(rift.level(), destination.x, destination.y, destination.z,
                    Set.of(), player.getYRot(), player.getXRot(), true);
            player.resetFallDistance();
            rift.level().sendParticles(ParticleTypes.REVERSE_PORTAL,
                    origin.x, origin.y + 1.0, origin.z, 45, 0.6, 1.0, 0.6, 0.08);
            rift.level().sendParticles(ParticleTypes.PORTAL,
                    destination.x, destination.y + 1.0, destination.z, 60, 0.7, 1.0, 0.7, 0.1);
            HudPause.show(player, "§aĐã đến block thứ " + settings(player).riftDistance() + "!");
            RIFTS.remove(id);
        }
    }

    private static void tickAdvancedSkills(ServerPlayer player) {
        if (!player.isAlive()) return;
        long now = OmniBookStateAccess.now(player);
        CultivationSkillState state = cultivationState(player);

        if (state.trackingActive(now) && now % 5L == 0L) {
            ServerLevel level = (ServerLevel) player.level();
            Vec3 center = player.position();
            AABB searchBox = player.getBoundingBox().inflate(TRACKING_RADIUS);
            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, searchBox,
                    entity -> entity != player && !(entity instanceof ArmorStand)
                            && entity.position().distanceToSqr(center) <= TRACKING_RADIUS_SQR)) {
                // Do not overwrite an existing source of Glowing. Our 30-tick pulse is
                // refreshed every 5 ticks and fades shortly after tracking expires.
                if (!target.hasEffect(MobEffects.GLOWING)) {
                    target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 30, 0, true, false, false));
                }
            }
        }

        if (state.stealthActive(now) && now % 10L == 0L && !player.hasEffect(MobEffects.INVISIBILITY)) {
            // Reapply a short pulse if another mechanic (for example, milk) removed it.
            player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 15, 0, false, false, true));
        }

        if (state.restorationActive(now) && now % 10L == 0L) {
            removeHarmfulEffects(player);
        }
    }

    public static String advancedSkillStatus(ServerPlayer player, String skill) {
        long now = OmniBookStateAccess.now(player);
        CultivationSkillState state = cultivationState(player);
        return switch (skill) {
            case "tracking" -> statusLine("Truy Vết", state.trackingEndsAt(), state.trackingReadyAt(), now);
            case "execution" -> statusLine("Diệt Sát", 0L, state.executionReadyAt(), now);
            case "stealth" -> statusLine("Ẩn Thân", state.stealthEndsAt(), state.stealthReadyAt(), now);
            case "restore" -> statusLine("Hồi Phục", state.restorationEndsAt(), state.restorationReadyAt(), now);
            default -> "Không rõ kỹ năng";
        };
    }

    private static String statusLine(String label, long activeUntil, long readyAt, long now) {
        if (now < activeUntil) return "§a" + label + " — đang hoạt động: " + seconds(activeUntil - now) + " giây";
        if (now < readyAt) return "§c" + label + " — hồi chiêu: " + seconds(readyAt - now) + " giây";
        return "§f" + label + " — sẵn sàng";
    }

    /**
     * Called by TickManagerMixin on both logical sides. Skipping the entity at the level's
     * tick-manager gate pauses its complete tick (AI, physics, projectile logic, TNT fuse,
     * effects and timers) without writing NoAI or zero velocity into entity data.
     */
    public static boolean shouldFreezeEntity(Entity entity) {
        if (entity == null || entity.isRemoved() || entity instanceof Player) return false;
        // Never freeze a vehicle carrying a player, or an entity inside that vehicle's
        // passenger tree. Checking the root prevents nested passenger chains being caught.
        Entity rootVehicle = entity.getRootVehicle();
        if (rootVehicle.countPlayerPassengers() > 0) return false;

        if (!(entity instanceof Enemy) && !(entity instanceof Projectile) && !(entity instanceof PrimedTnt)) {
            return false;
        }

        if (entity.level().isClientSide()) {
            // TimeStopSync is non-persistent and synced to every client for smooth client rendering.
            for (Player owner : entity.level().players()) {
                TimeStopSync sync = owner.getAttached(TimeStopSync.TYPE);
                if (sync == null || !sync.active() || entity.level().getGameTime() >= sync.expiresAt()) continue;
                if (insideTimeStop(entity, sync.centerX(), sync.centerY(), sync.centerZ(), sync.radius())) {
                    return true;
                }
            }
            return false;
        }

        for (TimeStop stop : TIME_STOPS.values()) {
            if (stop.level() != entity.level() || stop.level().getGameTime() >= stop.expiresAt()) continue;
            if (insideTimeStop(entity, stop.center().x, stop.center().y, stop.center().z, stop.radius())) {
                return true;
            }
        }
        return false;
    }

    private static boolean insideTimeStop(Entity entity, double centerX, double centerY, double centerZ, int radius) {
        double dx = entity.getX() - centerX;
        double dz = entity.getZ() - centerZ;
        return dx * dx + dz * dz <= (double) radius * radius
                && Math.abs(entity.getY() - centerY) <= radius;
    }

    private static void tickTimeStopVisuals() {
        for (TimeStop stop : TIME_STOPS.values()) {
            if (stop.level().getGameTime() % 5L == 0L) drawTimeStop(stop);
        }
    }

    private static void clearTimeStop(ServerPlayer player, boolean startPostCooldown) {
        TimeStop removed = TIME_STOPS.remove(player.getUUID());
        if (removed != null && startPostCooldown) {
            OmniBookState state = OmniBookStateAccess.get(player);
            long readyAt = OmniBookStateAccess.now(player) + TIME_STOP_POST_COOLDOWN_TICKS;
            OmniBookStateAccess.set(player, state.withTimeStopReadyAt(readyAt));
        }
        if (TimeStopSync.TYPE != null) {
            TimeStopSync current = player.getAttached(TimeStopSync.TYPE);
            if (current != null && current.active()) {
                player.setAttached(TimeStopSync.TYPE, TimeStopSync.INACTIVE);
            }
        }
    }

    private static void clearAllTimeStops(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            clearTimeStop(player, true);
        }
        TIME_STOPS.clear();
    }

    private static void drawTimeStop(TimeStop stop) {
        Vec3 center = stop.center();
        double radius = stop.radius();
        for (int i = 0; i < 48; i++) {
            double angle = Math.PI * 2.0 * i / 48.0;
            double x = center.x + Math.cos(angle) * radius;
            double z = center.z + Math.sin(angle) * radius;
            stop.level().sendParticles(ParticleTypes.END_ROD, x, center.y + 0.15, z,
                    1, 0.02, 0.04, 0.02, 0.0);
            if (i % 4 == 0) {
                stop.level().sendParticles(ParticleTypes.REVERSE_PORTAL, x, center.y + 0.2, z,
                        2, 0.08, 0.12, 0.08, 0.01);
            }
        }
    }

    private static void drawRift(Rift rift) {
        Vec3 center = rift.center();
        ServerLevel level = rift.level();
        Vec3 right = new Vec3(-rift.normal().z, 0.0, rift.normal().x);
        for (int i = 0; i < 24; i++) {
            double angle = Math.PI * 2.0 * i / 24.0;
            Vec3 point = center.add(right.scale(Math.cos(angle) * 0.85))
                    .add(0.0, Math.sin(angle) * 1.45, 0.0);
            level.sendParticles(ParticleTypes.END_ROD, point.x, point.y, point.z,
                    1, 0.02, 0.02, 0.02, 0.003);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, point.x, point.y, point.z,
                    2, 0.04, 0.05, 0.04, 0.02);
            level.sendParticles(ParticleTypes.PORTAL, point.x, point.y, point.z,
                    2, 0.04, 0.05, 0.04, 0.02);
        }
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, center.x, center.y, center.z,
                8, 0.25, 0.7, 0.08, 0.06);
    }
}
