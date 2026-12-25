package vn.omnibook.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping.Category;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.lwjgl.glfw.GLFW;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import vn.omnibook.OmniBookMod;

public final class OmniBookClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyMapping uyApKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.omni_book.uyap", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, Category.MISC));
        KeyMapping riftKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.omni_book.rift", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, Category.MISC));
        KeyMapping airWalkKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.omni_book.air_walk", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.getConnection() == null) return;
            if (uyApKey.consumeClick()) client.player.connection.sendCommand("omnibook cast uyap");
            if (riftKey.consumeClick()) client.player.connection.sendCommand("omnibook cast rift");
            if (airWalkKey.consumeClick()) client.player.connection.sendCommand("omnibook cast airwalk");
        });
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
