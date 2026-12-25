package vn.omnibook.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import vn.omnibook.OmniBookMod;

public final class OmniBookClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        UseItemCallback.EVENT.register((player, level, hand) -> {
            if (!level.isClientSide()) return InteractionResult.PASS;
            if (!player.getItemInHand(hand).is(OmniBookMod.OMNI_BOOK)) return InteractionResult.PASS;
            // Do not pop up the menu while the main hand is using something else.
            if (hand == InteractionHand.OFF_HAND && !player.getMainHandItem().isEmpty()) return InteractionResult.PASS;
            Minecraft.getInstance().gui.setScreen(new OmniBookScreen());
            return InteractionResult.SUCCESS;
        });
    }
}
