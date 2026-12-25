package vn.omnibook.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.AxeItem;
import net.minecraft.tags.ItemTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.omnibook.OmniBookMod;
import vn.omnibook.data.CultivationSkillState;
import vn.omnibook.data.OmniBookState;
import vn.omnibook.data.OmniBookStateAccess;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
    private void omniBook$cancelAllDamageWhileShielded(ServerLevel level, DamageSource source, float amount,
                                                        CallbackInfoReturnable<Boolean> cir) {
        if (!((Object) this instanceof ServerPlayer player)) return;
        // /kill and the void must still work while shielded.
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        OmniBookState state = OmniBookStateAccess.get(player);
        long now = OmniBookStateAccess.now(player);
        if (state.shieldActive(now) || state.nearDeathActive(now)) {
            cir.setReturnValue(false);
            return;
        }

        CultivationSkillState skillState = player.getAttached(CultivationSkillState.TYPE);
        if (skillState != null && skillState.stealthActive(now) && isHostileMobAttack(source)) {
            cir.setReturnValue(false);
        }
    }

    private static boolean isHostileMobAttack(DamageSource source) {
        Entity attacker = source.getEntity();
        Entity direct = source.getDirectEntity();
        if (attacker instanceof Enemy || direct instanceof Enemy) return true;
        return direct instanceof Projectile projectile && projectile.getOwner() instanceof Enemy;
    }

    @ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float omniBook$multiplyPlayerDamage(float amount,
                                                @Local(argsOnly = true) DamageSource source) {
        Entity responsible = source.getEntity();
        if (!(responsible instanceof ServerPlayer player)) return amount;
        // Never amplify damage the player does to themselves (own TNT, arrows...).
        if ((Object) this == player) return amount;

        OmniBookState state = OmniBookStateAccess.get(player);
        long now = OmniBookStateAccess.now(player);
        float multiplier = state.damageActive(now) ? state.damageLevel() : 1.0f;

        boolean bookInOffhand = player.getOffhandItem().is(OmniBookMod.OMNI_BOOK);
        boolean directMeleeHit = source.getDirectEntity() == player;
        if (bookInOffhand && directMeleeHit) {
            if (player.getMainHandItem().getItem() instanceof AxeItem) {
                multiplier *= 3.0f;
            } else if (player.getMainHandItem().is(ItemTags.SWORDS)) {
                multiplier *= 10.0f;
            }
        }
        return amount * multiplier;
    }
}
