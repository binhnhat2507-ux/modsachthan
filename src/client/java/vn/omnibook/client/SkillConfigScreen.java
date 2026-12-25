package vn.omnibook.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import vn.omnibook.data.SkillSettings;

/** Small in-book configuration page for the cultivation skills. */
public final class SkillConfigScreen extends Screen {
    private int uyApRadius;
    private int riftDistance;

    public SkillConfigScreen() {
        super(Component.literal("Cấu hình kỹ năng"));
        var player = Minecraft.getInstance().player;
        SkillSettings saved = player == null ? null : player.getAttached(SkillSettings.TYPE);
        if (saved == null) saved = SkillSettings.DEFAULT;
        uyApRadius = saved.uyRadius();
        riftDistance = saved.riftDistance();
    }

    @Override protected void init() {
        int cx = width / 2, top = height / 2 - 86;
        addRenderableWidget(Button.builder(Component.literal("−"), b -> updateUy(-1)).bounds(cx - 90, top + 22, 24, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+"), b -> updateUy(1)).bounds(cx + 66, top + 22, 24, 20).build());
        addRenderableWidget(Button.builder(Component.literal("−"), b -> updateRift(-1)).bounds(cx - 90, top + 65, 24, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+"), b -> updateRift(1)).bounds(cx + 66, top + 65, 24, 20).build());
        addCastButton(cx - 102, top + 110, "UY ÁP", "uyap");
        addCastButton(cx - 33, top + 110, "MỞ CỔNG", "rift");
        addCastButton(cx + 36, top + 110, "BAY", "airwalk");
        addRenderableWidget(Button.builder(Component.literal("QUAY LẠI SÁCH"), b -> Minecraft.getInstance().gui.setScreen(new OmniBookScreen()))
                .bounds(cx - 75, top + 134, 150, 20).build());
    }

    // Closes the book so the result is visible and the player can walk into the portal.
    private void addCastButton(int x, int y, String label, String skill) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> {
            send("omnibook cast " + skill);
            Minecraft.getInstance().gui.setScreen(null);
        }).bounds(x, y, 66, 20).build());
    }

    private void updateUy(int delta) {
        uyApRadius = Math.max(10, Math.min(40, uyApRadius + delta));
        send("omnibook skill uyap " + uyApRadius);
    }
    private void updateRift(int delta) {
        riftDistance = Math.max(10, Math.min(100, riftDistance + delta));
        send("omnibook skill rift " + riftDistance);
    }
    private void send(String command) {
        if (minecraft != null && minecraft.player != null && minecraft.getConnection() != null)
            minecraft.getConnection().sendCommand(command);
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, width, height, 0xB0000000);
        int cx = width / 2, top = height / 2 - 86;
        g.fill(cx - 110, top, cx + 110, top + 172, 0xFF3B2418);
        g.fill(cx - 106, top + 4, cx + 106, top + 168, 0xFFE9D3A7);
        g.centeredText(font, Component.literal("KỸ NĂNG TU LUYỆN"), cx, top + 10, 0xFF57351D);
        g.centeredText(font, Component.literal("Bán kính Uy Áp"), cx, top + 24, 0xFF49301D);
        g.centeredText(font, Component.literal(uyApRadius + " block"), cx, top + 35, 0xFF7652A5);
        g.centeredText(font, Component.literal("Khoảng cách cổng"), cx, top + 67, 0xFF49301D);
        g.centeredText(font, Component.literal(riftDistance + " block"), cx, top + 78, 0xFF258A87);
        g.centeredText(font, Component.literal("Cần cầm sách ở tay trái"), cx, top + 158, 0xFF60462C);
        super.extractRenderState(g, mouseX, mouseY, partialTick);
    }
    @Override public boolean isPauseScreen() { return false; }
}
