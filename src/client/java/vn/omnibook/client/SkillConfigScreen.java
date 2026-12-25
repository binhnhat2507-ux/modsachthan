package vn.omnibook.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import vn.omnibook.data.SkillSettings;

/** High-contrast controls for the two special abilities. */
public final class SkillConfigScreen extends Screen {
    private static final int PANEL_WIDTH = 370;
    private static final int PANEL_HEIGHT = 230;
    private static final int TEXT = 0xFFF5F7FB;
    private static final int MUTED = 0xFFB8C4D5;
    private static final int ACCENT = 0xFFFFD166;
    private int timeStopRadius;
    private int riftDistance;

    public SkillConfigScreen() {
        super(Component.literal("Cấu hình kỹ năng đặc biệt"));
        var player = Minecraft.getInstance().player;
        SkillSettings saved = player == null ? null : player.getAttached(SkillSettings.TYPE);
        if (saved == null) saved = SkillSettings.DEFAULT;
        timeStopRadius = saved.timeStopRadius();
        riftDistance = saved.riftDistance();
    }

    private int left() { return Math.max(6, (width - PANEL_WIDTH) / 2); }
    private int top() { return Math.max(6, (height - PANEL_HEIGHT) / 2); }

    @Override
    protected void init() {
        int cx = width / 2;
        int y = top();

        // Time-stop radius: 10 to 50 blocks.
        addButton(cx - 154, y + 68, 42, "−10", () -> updateTimeRadius(-10));
        addButton(cx - 108, y + 68, 34, "−1", () -> updateTimeRadius(-1));
        addButton(cx + 74, y + 68, 34, "+1", () -> updateTimeRadius(1));
        addButton(cx + 112, y + 68, 42, "+10", () -> updateTimeRadius(10));

        // Rift distance: 1 to 100 blocks, with both fine and coarse adjustment.
        addButton(cx - 154, y + 128, 42, "−10", () -> updateRiftDistance(-10));
        addButton(cx - 108, y + 128, 34, "−1", () -> updateRiftDistance(-1));
        addButton(cx + 74, y + 128, 34, "+1", () -> updateRiftDistance(1));
        addButton(cx + 112, y + 128, 42, "+10", () -> updateRiftDistance(10));

        addRenderableWidget(Button.builder(Component.literal("NGƯNG ĐỌNG  [G]"), b -> cast("timestop"))
                .bounds(cx - 154, y + 170, 148, 20).build());
        addRenderableWidget(Button.builder(Component.literal("MỞ CỔNG  [H]"), b -> cast("rift"))
                .bounds(cx + 6, y + 170, 148, 20).build());
        addRenderableWidget(Button.builder(Component.literal("QUAY LẠI SÁCH"), b ->
                        Minecraft.getInstance().gui.setScreen(new OmniBookScreen()))
                .bounds(cx - 75, y + 202, 150, 20).build());
    }

    private void addButton(int x, int y, int width, String label, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), button -> action.run())
                .bounds(x, y, width, 20).build());
    }

    private void updateTimeRadius(int delta) {
        timeStopRadius = Math.max(10, Math.min(50, timeStopRadius + delta));
        send("omnibook skill timestop " + timeStopRadius);
    }

    private void updateRiftDistance(int delta) {
        riftDistance = Math.max(1, Math.min(100, riftDistance + delta));
        send("omnibook skill rift " + riftDistance);
    }

    private void cast(String skill) {
        send("omnibook cast " + skill);
        Minecraft.getInstance().gui.setScreen(null);
    }

    private void send(String command) {
        if (minecraft != null && minecraft.player != null && minecraft.getConnection() != null) {
            minecraft.getConnection().sendCommand(command);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int x = left();
        int y = top();
        g.fill(0, 0, width, height, 0xB9000000);
        panel(g, x, y, PANEL_WIDTH, PANEL_HEIGHT, 0xFF101722, 0xFF1D2938, 0xFF53657C, 0xFF8194AB);
        g.centeredText(font, Component.literal("KỸ NĂNG ĐẶC BIỆT"), width / 2, y + 14, ACCENT);
        g.centeredText(font, Component.literal("NGƯNG ĐỌNG THỜI GIAN"), width / 2, y + 42, TEXT);
        g.centeredText(font, Component.literal("Bán kính"), width / 2, y + 56, MUTED);
        g.centeredText(font, Component.literal(timeStopRadius + " BLOCK"), width / 2, y + 74, 0xFF65D6A3);
        g.fill(x + 16, y + 98, x + PANEL_WIDTH - 16, y + 99, 0xFF435268);
        g.centeredText(font, Component.literal("XÉ RÁCH KHÔNG GIAN"), width / 2, y + 110, TEXT);
        g.centeredText(font, Component.literal("Block đích (ô cổng được tính là số 1)"), width / 2, y + 120, MUTED);
        g.centeredText(font, Component.literal("BLOCK THỨ " + riftDistance), width / 2, y + 135, 0xFF75C8FF);
        g.centeredText(font, Component.literal("Cần cầm sách ở tay trái. Thời gian ngưng đọng: 20 giây."),
                width / 2, y + 192, MUTED);
        super.extractRenderState(g, mouseX, mouseY, partialTick);
    }

    private void panel(GuiGraphicsExtractor g, int x, int y, int w, int h,
                       int shadow, int fill, int border, int highlight) {
        g.fill(x, y, x + w, y + h, shadow);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, border);
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, fill);
        g.fill(x + 3, y + 3, x + w - 3, y + 4, highlight);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
