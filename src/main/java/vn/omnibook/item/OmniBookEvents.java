package vn.omnibook.item;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.tags.ItemTags;
import net.minecraft.network.chat.Component;
import vn.omnibook.OmniBookMod;
import vn.omnibook.data.OmniBookState;
import vn.omnibook.data.OmniBookStateAccess;
import vn.omnibook.skill.CultivationSkills;

public final class OmniBookEvents {
    private OmniBookEvents() {}

    private static final TagKey<Block> DIAMOND_ORES = oreTag("diamond_ores");
    private static final TagKey<Block> GOLD_ORES = oreTag("gold_ores");

    private static TagKey<Block> oreTag(String path) {
        return TagKey.create(Registries.BLOCK, Identifier.withDefaultNamespace(path));
    }

    public static void register() {
        ServerPlayerEvents.JOIN.register(OmniBookEvents::onJoin);
        ServerTickEvents.END_SERVER_TICK.register(OmniBookEvents::onServerTick);
        ServerLivingEntityEvents.ALLOW_DEATH.register(OmniBookEvents::onAllowDeath);
        ServerLivingEntityEvents.AFTER_DEATH.register(OmniBookEvents::onAfterDeath);
        LootTableEvents.MODIFY_DROPS.register((table, context, drops) -> multiplyOreDrops(context, drops));
    }

    private static void onJoin(ServerPlayer player) {
        OmniBookState state = OmniBookStateAccess.get(player);
        if (state.bookGiven()) return;

        boolean alreadyHasBook = false;
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            if (player.getInventory().getItem(slot).is(OmniBookMod.OMNI_BOOK)) {
                alreadyHasBook = true;
                break;
            }
        }
        if (!alreadyHasBook) {
            ItemStack book = new ItemStack(OmniBookMod.OMNI_BOOK);
            boolean placed = false;
            // Prefer an empty hotbar slot so the book is immediately available on a new world.
            for (int slot = 0; slot < 9; slot++) {
                if (player.getInventory().getItem(slot).isEmpty()) {
                    player.getInventory().setItem(slot, book);
                    placed = true;
                    break;
                }
            }
            if (!placed && !player.getInventory().add(book)) {
                player.drop(book, false);
            }
        }
        OmniBookStateAccess.set(player, state.withBookGiven(true));
        player.sendSystemMessage(Component.literal("§b✦ Bạn nhận được Quyển Sách Toàn Năng. Nhấp chuột phải để mở!"));
    }

    private static void onServerTick(MinecraftServer server) {
        long now = server.overworld().getGameTime();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            OmniBookState state = OmniBookStateAccess.get(player);

            // Compact action-bar HUD: refresh twice per second while an ability is active or cooling down.
            if (now % 10L == 0L && !HudPause.isPaused(player, now)) {
                String hud = buildHud(player, state, now);
                if (!hud.isEmpty()) {
                    player.sendOverlayMessage(Component.literal(hud));
                }
            }

            if (state.speedActive(now) && state.speedLevel() > 1) {
                int amplifier = (state.speedLevel() - 1) * 5 - 1;
                player.addEffect(new MobEffectInstance(MobEffects.SPEED, 5, amplifier, false, false, true));
            }

            boolean bookInOffhand = player.getOffhandItem().is(OmniBookMod.OMNI_BOOK);
            if (bookInOffhand && now % 5L == 0L) collectNearbyItems(player);

            if (bookInOffhand && player.getItemBySlot(EquipmentSlot.FEET).is(ItemTags.FOOT_ARMOR)) {
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 5, 0, false, false, true));
            }
        }
    }


    // Picks up drops around the player. playerTouch is the vanilla pickup, so it still
    // honours the pickup delay and a full inventory.
    private static void collectNearbyItems(ServerPlayer player) {
        if (!player.isAlive() || player.isSpectator()) return;
        // Items the player threw away on purpose are left alone.
        for (ItemEntity item : player.level().getEntitiesOfClass(ItemEntity.class,
                player.getBoundingBox().inflate(6.0), drop -> drop.getOwner() != player)) {
            item.playerTouch(player);
        }
    }

    private static String buildHud(ServerPlayer player, OmniBookState state, long now) {
        java.util.List<String> parts = new java.util.ArrayList<>();
        addHudPart(parts, "CẬN TỬ", state.nearDeathEndsAt(), state.nearDeathReadyAt(), now);
        addHudPart(parts, "ST x" + state.damageLevel(), state.damageEndsAt(), state.damageReadyAt(), now);
        addHudPart(parts, "Tốc x" + state.speedLevel(), state.speedEndsAt(), state.speedReadyAt(), now);
        addHudPart(parts, "Đào x" + state.miningLevel(), state.miningEndsAt(), state.miningReadyAt(), now);
        addHudPart(parts, "Khiên", state.shieldEndsAt(), state.shieldReadyAt(), now);
        String timeStop = CultivationSkills.timeStopHud(player);
        if (!timeStop.isEmpty()) parts.add(timeStop);
        return parts.isEmpty() ? "" : "§b✦ " + String.join(" §8• §f", parts);
    }

    private static void addHudPart(java.util.List<String> parts, String label,
                                   long activeUntil, long readyAt, long now) {
        if (now < activeUntil) {
            parts.add("§a" + label + " " + clock(activeUntil - now));
        } else if (now < readyAt) {
            parts.add("§c" + label + " CD " + clock(readyAt - now));
        }
    }

    private static String clock(long ticks) {
        long totalSeconds = Math.max(0L, (ticks + 19L) / 20L);
        return String.format(java.util.Locale.ROOT, "%02d:%02d", totalSeconds / 60L, totalSeconds % 60L);
    }

    // Called when damage would kill. Returning false keeps the entity alive.
    private static boolean onAllowDeath(LivingEntity entity, DamageSource source, float amount) {
        if (!(entity instanceof ServerPlayer player)) return true;
        // /kill and the void still kill, the same rule as the shield.
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return true;
        if (!player.getOffhandItem().is(OmniBookMod.OMNI_BOOK)) return true;

        OmniBookState state = OmniBookStateAccess.get(player);
        long now = OmniBookStateAccess.now(player);
        if (now < state.nearDeathReadyAt()) return true;

        player.setHealth(1.0F);
        OmniBookStateAccess.set(player, state.startNearDeath(now));
        HudPause.show(player, "§c✦ CẬN TỬ! Bạn bất tử trong 30 giây.");
        return false;
    }

    private static void onAfterDeath(LivingEntity entity, DamageSource source) {
        if (!(entity instanceof ServerPlayer player)) return;

        // The state is copied to the respawned player, so invincibility must not carry over.
        OmniBookState state = OmniBookStateAccess.get(player);
        long now = OmniBookStateAccess.now(player);
        if (state.nearDeathActive(now)) OmniBookStateAccess.set(player, state.endNearDeath(now));

        // Vanilla already drops the book when keepInventory is false. If keepInventory is
        // enabled, take it out of the retained inventory and drop it at the death position.
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.is(OmniBookMod.OMNI_BOOK)) {
                ItemStack removed = player.getInventory().removeItem(slot, stack.getCount());
                if (!removed.isEmpty()) player.drop(removed, true);
            }
        }
    }

    // Runs while the loot is being generated, so only the drops of this very block are
    // changed (Fortune is already applied). Items lying in the world are never touched.
    private static void multiplyOreDrops(LootContext context, java.util.List<ItemStack> drops) {
        BlockState state = context.getOptionalParameter(LootContextParams.BLOCK_STATE);
        if (state == null || !(state.is(DIAMOND_ORES) || state.is(GOLD_ORES))) return;
        if (!(context.getOptionalParameter(LootContextParams.THIS_ENTITY) instanceof ServerPlayer player)) return;
        if (!player.getOffhandItem().is(OmniBookMod.OMNI_BOOK)) return;
        if (!player.getMainHandItem().is(ItemTags.PICKAXES)) return;

        java.util.List<ItemStack> result = new java.util.ArrayList<>();
        for (ItemStack stack : drops) {
            // Silk Touch drops the ore block itself, which is deliberately left as is.
            if (!(stack.is(Items.DIAMOND) || stack.is(Items.RAW_GOLD) || stack.is(Items.GOLD_NUGGET))) {
                result.add(stack);
                continue;
            }
            int remaining = stack.getCount() * 10;
            while (remaining > 0) {
                int amount = Math.min(remaining, stack.getMaxStackSize());
                result.add(stack.copyWithCount(amount));
                remaining -= amount;
            }
        }
        drops.clear();
        drops.addAll(result);
    }
}
