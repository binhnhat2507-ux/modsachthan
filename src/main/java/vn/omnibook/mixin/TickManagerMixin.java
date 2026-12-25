package vn.omnibook.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.TickRateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.omnibook.skill.CultivationSkills;

/** Adds OmniBook's per-entity time-stop zones to Minecraft's native entity tick gate. */
@Mixin(TickRateManager.class)
public abstract class TickManagerMixin {
    @Inject(method = "isEntityFrozen", at = @At("RETURN"), cancellable = true)
    private void omniBook$freezeEntitiesInsideTimeStop(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue() && CultivationSkills.shouldFreezeEntity(entity)) {
            cir.setReturnValue(true);
        }
    }
}
