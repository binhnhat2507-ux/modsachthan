package vn.omnibook.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping.Category;
import net.minecraft.world.InteractionResult;
import org.lwjgl.glfw.GLFW;
import vn.omnibook.OmniBookMod;

public final class OmniBookClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyMapping timeStopKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.omni_book.time_stop", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, Category.MISC));
        KeyMapping riftKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.omni_book.rift", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.getConnection() == null) return;
            if (timeStopKey.consumeClick()) client.player.connection.sendCommand("omnibook cast timestop");
            if (riftKey.consumeClick()) client.player.connection.sendCommand("omnibook cast rift");
        });

        UseItemCallback.EVENT.register((player, level, hand) -> {
            if (!level.isClientSide()) return InteractionResult.PASS;
            if (!player.getItemInHand(hand).is(OmniBookMod.OMNI_BOOK)) return InteractionResult.PASS;
            Minecraft.getInstance().gui.setScreen(new OmniBookScreen());
            return InteractionResult.SUCCESS;
        });
    }
}
