package vn.omnibook.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.omnibook.OmniBookMod;
import vn.omnibook.data.OmniBookState;

@Mixin(Player.class)
public abstract class PlayerMixin {
    @Inject(method = "getDestroySpeed", at = @At("RETURN"), cancellable = true)
    private void omniBook$multiplyMiningSpeed(BlockState state, CallbackInfoReturnable<Float> cir) {
        Player self = (Player) (Object) this;
        OmniBookState power = self.getAttached(OmniBookState.TYPE);
        long now = self.level().getGameTime();
        double multiplier = power != null && power.miningActive(now) ? power.miningLevel() : 1.0;

        if (self.getOffhandItem().is(OmniBookMod.OMNI_BOOK)
                && self.getMainHandItem().is(ItemTags.PICKAXES)) {
            multiplier *= 3.0;
        }
        if (multiplier > 1.0) {
            cir.setReturnValue((float) (cir.getReturnValue() * multiplier));
        }
    }
}
