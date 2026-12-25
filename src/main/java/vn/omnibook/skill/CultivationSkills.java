package vn.omnibook.skill;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import vn.omnibook.OmniBookMod;
import vn.omnibook.data.SkillSettings;
import vn.omnibook.item.HudPause;

/** Server-authoritative gameplay logic for Uy Ap, Space Rift and Air Walk. */
public final class CultivationSkills {
    private CultivationSkills() {}
    private static final Map<UUID, Long> UY_END = new ConcurrentHashMap<>(), UY_READY = new ConcurrentHashMap<>();
    private static final Map<UUID, Rift> RIFTS = new ConcurrentHashMap<>();
    private static final Set<UUID> AIR_WALK = ConcurrentHashMap.newKeySet();
    private record Rift(ServerLevel level, Vec3 center, Vec3 destination, Vec3 normal, long expires) {}

    public static void register() {
        // Flight is saved in the player data, so switch it off before the player is saved.
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            UUID id = handler.getPlayer().getUUID();
            if (AIR_WALK.remove(id)) restoreFlight(handler.getPlayer());
            RIFTS.remove(id);
        });
        // Closing a world saves players before disconnecting them, so switch flight off first.
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                if (AIR_WALK.remove(p.getUUID())) restoreFlight(p);
            }
        });
        // These times belong to one world; do not carry them into the next one.
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            UY_END.clear(); UY_READY.clear(); RIFTS.clear(); AIR_WALK.clear();
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            long now = server.overworld().getGameTime();
            for (ServerPlayer p : server.getPlayerList().getPlayers()) tick(p, now);
        });
    }
    private static SkillSettings settings(ServerPlayer p) {
        SkillSettings saved = p.getAttached(SkillSettings.TYPE);
        return saved == null ? SkillSettings.DEFAULT : saved;
    }
    private static boolean hasBook(ServerPlayer p) { return p.getOffhandItem().is(OmniBookMod.OMNI_BOOK); }
    private static void requireBook(ServerPlayer p) { HudPause.show(p, "§cHãy cầm Quyển Sách Toàn Năng ở tay trái."); }
    private static long seconds(long ticks) { return Math.max(0, (ticks + 19) / 20); }

    public static void castUyAp(ServerPlayer p) {
        if (!hasBook(p)) { requireBook(p); return; }
        long now = p.level().getServer().overworld().getGameTime(), ready = UY_READY.getOrDefault(p.getUUID(), 0L);
        if (now < ready) { HudPause.show(p, "§cUy Áp hồi chiêu: " + seconds(ready-now) + " giây."); return; }
        UY_END.put(p.getUUID(), now + 400L); UY_READY.put(p.getUUID(), now + 1000L);
        HudPause.show(p, "§5✦ Uy Áp khai mở trong 20 giây!");
    }
    public static void setUyRadius(ServerPlayer p, int radius) { p.setAttached(SkillSettings.TYPE, new SkillSettings(radius, settings(p).riftDistance())); HudPause.show(p, "§5Bán kính Uy Áp: " + radius + " block."); }
    public static void setRiftDistance(ServerPlayer p, int distance) { p.setAttached(SkillSettings.TYPE, new SkillSettings(settings(p).uyRadius(), distance)); HudPause.show(p, "§aKhoảng cách cổng: " + distance + " block."); }

    public static void castRift(ServerPlayer p) {
        if (!hasBook(p)) { requireBook(p); return; }
        Vec3 look = p.getLookAngle().normalize();
        int distance = settings(p).riftDistance();
        Vec3 destination = p.position().add(look.scale(distance));
        Vec3 normal = new Vec3(look.x, 0, look.z).normalize();
        if (normal.lengthSqr() < 0.001) normal = new Vec3(0, 0, 1);
        Vec3 center = p.position().add(normal.scale(2.0)).add(0, p.getBbHeight() * .55, 0);
        RIFTS.put(p.getUUID(), new Rift((ServerLevel)p.level(), center, destination, normal, p.level().getGameTime()+300L));
        HudPause.show(p, "§a✦ Cổng không gian đã mở. Hãy bước xuyên qua!");
    }
    public static void toggleAirWalk(ServerPlayer p) {
        if (!hasBook(p)) { requireBook(p); return; }
        UUID id=p.getUUID();
        if (AIR_WALK.remove(id)) {
            restoreFlight(p);
            HudPause.show(p,"§7Đạp Không Mà Đi đã tắt.");
        } else {
            AIR_WALK.add(id); p.getAbilities().mayfly=true; p.getAbilities().flying=true; p.onUpdateAbilities();
            HudPause.show(p,"§b✦ Đạp Không Mà Đi đã khai mở.");
        }
    }

    private static void tick(ServerPlayer p, long now) {
        UUID id=p.getUUID();
        if (!hasBook(p)) {
            if (AIR_WALK.remove(id)) restoreFlight(p);
            RIFTS.remove(id); return;
        }
        Long end=UY_END.get(id);
        if (end!=null && now<end) {
            int radius=settings(p).uyRadius();
            for (LivingEntity e:p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(radius),
                    e->e!=p && !(e instanceof ServerPlayer) && e.isAlive() && !e.isAlliedTo(p))) {
                e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,25,e.getMaxHealth()>=100?0:1,true,true,true));
                if(now%8==0) ((ServerLevel)p.level()).sendParticles(ParticleTypes.REVERSE_PORTAL,e.getX(),e.getY()+e.getBbHeight(),e.getZ(),3,.3,.15,.3,.01);
            }
            if(now%5==0) ((ServerLevel)p.level()).sendParticles(ParticleTypes.PORTAL,p.getX(),p.getY()+.15,p.getZ(),16,radius/3.0,.1,radius/3.0,.03);
        } else if(end!=null) { UY_END.remove(id); HudPause.show(p,"§5Uy Áp kết thúc. Hồi chiêu 30 giây."); }

        Rift r=RIFTS.get(id);
        if(r!=null) {
            if(now>r.expires() || p.level()!=r.level()) RIFTS.remove(id);
            else {
                drawRift(r);
                Vec3 pos=p.position();
                if(new Vec3(pos.x-r.center().x,0,pos.z-r.center().z).lengthSqr()<1.2 && Math.abs(p.getY()+p.getBbHeight()*.5-r.center().y)<1.5) {
                    Vec3 dest=safeDestination(p,r.level(),r.destination());
                    if(dest==null) HudPause.show(p,"§cĐiểm đến không an toàn; cổng đã đóng.");
                    else {
                        p.teleportTo(r.level(),dest.x,dest.y,dest.z,Set.of(),p.getYRot(),p.getXRot(),true);
                        p.resetFallDistance();
                        r.level().sendParticles(ParticleTypes.REVERSE_PORTAL,pos.x,pos.y+1,pos.z,45,.6,1,.6,.08);
                        r.level().sendParticles(ParticleTypes.PORTAL,dest.x,dest.y+1,dest.z,60,.7,1,.7,.1);
                        HudPause.show(p,"§aĐã xuyên qua không gian!");
                    }
                    RIFTS.remove(id);
                }
            }
        }
        if(AIR_WALK.contains(id)) {
            if(!p.getAbilities().mayfly) { p.getAbilities().mayfly=true; p.getAbilities().flying=true; p.onUpdateAbilities(); }
            if(p.tickCount%6==0 && p.getDeltaMovement().horizontalDistanceSqr()>.0025) {
                ServerLevel l=(ServerLevel)p.level(); double y=p.getY()+.03;
                l.sendParticles(ParticleTypes.SPLASH,p.getX(),y,p.getZ(),5,.22,.01,.22,.01);
                l.sendParticles(ParticleTypes.BUBBLE,p.getX(),y+.02,p.getZ(),3,.18,.01,.18,.005);
            }
        }
    }
    // Rebuild flight from the current game mode, which may have changed while Air Walk was on.
    private static void restoreFlight(ServerPlayer p) {
        boolean wasFlying = p.getAbilities().flying;
        p.gameMode.getGameModeForPlayer().updatePlayerAbilities(p.getAbilities());
        if (p.isCreative()) p.getAbilities().flying = wasFlying;
        p.onUpdateAbilities();
    }
    private static Vec3 safeDestination(ServerPlayer p,ServerLevel level,Vec3 wanted) {
        int x=BlockPos.containing(wanted).getX(), z=BlockPos.containing(wanted).getZ(), y0=BlockPos.containing(wanted).getY();
        // Load the target chunk first: an unloaded chunk reports no collision at all.
        level.getChunk(x >> 4, z >> 4);
        for(int i=0;i<=8;i++) {
            Vec3 at=new Vec3(x+.5,y0-i,z+.5); AABB box=p.getBoundingBox().move(at.subtract(p.position()));
            if(level.getWorldBorder().isWithinBounds(at) && level.noCollision(p,box) && !level.containsAnyLiquid(box)
                    && level.getBlockState(BlockPos.containing(at.x,at.y-.1,at.z)).isSolid()) return at;
        }
        return null;
    }
    private static void drawRift(Rift r) {
        Vec3 c=r.center(); ServerLevel l=r.level();
        Vec3 right = new Vec3(-r.normal().z, 0, r.normal().x);
        for(int i=0;i<24;i++) {
            double a=Math.PI*2*i/24.0;
            Vec3 point = c.add(right.scale(Math.cos(a)*.85)).add(0, Math.sin(a)*1.45, 0);
            l.sendParticles(ParticleTypes.END_ROD,point.x,point.y,point.z,1,.02,.02,.02,.003);
            l.sendParticles(ParticleTypes.ELECTRIC_SPARK,point.x,point.y,point.z,2,.04,.05,.04,.02);
            l.sendParticles(ParticleTypes.PORTAL,point.x,point.y,point.z,2,.04,.05,.04,.02);
        }
        l.sendParticles(ParticleTypes.REVERSE_PORTAL,c.x,c.y,c.z,8,.25,.7,.08,.06);
    }
}
