package vn.omnibook.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import vn.omnibook.data.SkillSettings;
import vn.omnibook.data.CultivationSkillState;

/** High-contrast controls for the special abilities. */
public final class SkillConfigScreen extends Screen {
    private static final int PANEL_WIDTH = 420;
    private static final int PANEL_HEIGHT = 318;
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

    private int panelWidth() { return Math.max(1, Math.min(PANEL_WIDTH, width - 12)); }
    private int panelHeight() { return Math.max(1, Math.min(PANEL_HEIGHT, height - 12)); }
    private int left() { return Math.max(0, (width - panelWidth()) / 2); }
    private int top() { return Math.max(0, (height - panelHeight()) / 2); }
    private boolean compactLayout() { return panelWidth() < PANEL_WIDTH || panelHeight() < PANEL_HEIGHT; }
    private float compactScale() {
        return Math.min(1.0F, Math.max(0.05F, (panelHeight() - 12) / 213.0F));
    }
    private int compactOffset(int value) { return Math.round(value * compactScale()); }
    private int compactButtonHeight() { return Math.max(11, Math.round(18 * compactScale())); }
    private int compactBackHeight() { return Math.max(10, Math.round(14 * compactScale())); }

    @Override
    protected void init() {
        int cx = width / 2;
        int y = top();
        if (compactLayout()) {
            initCompact(left(), y, panelWidth());
            return;
        }

        addButton(cx - 154, y + 68, 42, "−10", () -> updateTimeRadius(-10));
        addButton(cx - 108, y + 68, 34, "−1", () -> updateTimeRadius(-1));
        addButton(cx + 74, y + 68, 34, "+1", () -> updateTimeRadius(1));
        addButton(cx + 112, y + 68, 42, "+10", () -> updateTimeRadius(10));
        addButton(cx - 154, y + 128, 42, "−10", () -> updateRiftDistance(-10));
        addButton(cx - 108, y + 128, 34, "−1", () -> updateRiftDistance(-1));
        addButton(cx + 74, y + 128, 34, "+1", () -> updateRiftDistance(1));
        addButton(cx + 112, y + 128, 42, "+10", () -> updateRiftDistance(10));

        addRenderableWidget(Button.builder(Component.literal("NGƯNG ĐỌNG  [G]"), b -> cast("timestop"))
                .bounds(cx - 154, y + 170, 148, 20).build());
        addRenderableWidget(Button.builder(Component.literal("MỞ CỔNG  [H]"), b -> cast("rift"))
                .bounds(cx + 6, y + 170, 148, 20).build());
        addRenderableWidget(Button.builder(Component.literal("TRUY VẾT  ·  50s / CD 20s"), b -> cast("tracking"))
                .bounds(cx - 194, y + 204, 190, 22).build());
        addRenderableWidget(Button.builder(Component.literal("DIỆT SÁT  ·  CD 30s"), b -> cast("execution"))
                .bounds(cx + 4, y + 204, 190, 22).build());
        addRenderableWidget(Button.builder(Component.literal("ẨN THÂN  ·  100s / CD 50s"), b -> cast("stealth"))
                .bounds(cx - 194, y + 232, 190, 22).build());
        addRenderableWidget(Button.builder(Component.literal("HỒI PHỤC  ·  200s / CD 50s"), b -> cast("restore"))
                .bounds(cx + 4, y + 232, 190, 22).build());
        addRenderableWidget(Button.builder(Component.literal("QUAY LẠI SÁCH"), b ->
                        Minecraft.getInstance().gui.setScreen(new OmniBookScreen()))
                .bounds(cx - 75, y + 290, 150, 20).build());
    }

    private void initCompact(int x, int y, int w) {
        int controlX = x + 8;
        int innerWidth = w - 16;
        int castWidth = Math.max(58, Math.min(170, innerWidth - 124));
        int controlGap = 2;
        int controlsWidth = innerWidth - castWidth - controlGap;
        float controlScale = controlsWidth / 113.0F;
        int[] widths = {
                Math.max(16, Math.round(27 * controlScale)),
                Math.max(16, Math.round(25 * controlScale)),
                Math.max(16, Math.round(25 * controlScale)),
                Math.max(18, Math.round(30 * controlScale))
        };
        int timeY = y + compactOffset(58);
        int riftY = y + compactOffset(119);
        int bx = controlX;
        addCompactButton(bx, timeY, widths[0], "−10", () -> updateTimeRadius(-10)); bx += widths[0] + controlGap;
        addCompactButton(bx, timeY, widths[1], "−1", () -> updateTimeRadius(-1)); bx += widths[1] + controlGap;
        addCompactButton(bx, timeY, widths[2], "+1", () -> updateTimeRadius(1)); bx += widths[2] + controlGap;
        addCompactButton(bx, timeY, widths[3], "+10", () -> updateTimeRadius(10));
        String timeCastLabel = w < 240 ? "DÙNG [G]" : "KÍCH HOẠT [G]";
        addRenderableWidget(Button.builder(Component.literal(timeCastLabel), b -> cast("timestop"))
                .bounds(x + w - 8 - castWidth, timeY, castWidth, compactButtonHeight()).build());

        bx = controlX;
        addCompactButton(bx, riftY, widths[0], "−10", () -> updateRiftDistance(-10)); bx += widths[0] + controlGap;
        addCompactButton(bx, riftY, widths[1], "−1", () -> updateRiftDistance(-1)); bx += widths[1] + controlGap;
        addCompactButton(bx, riftY, widths[2], "+1", () -> updateRiftDistance(1)); bx += widths[2] + controlGap;
        addCompactButton(bx, riftY, widths[3], "+10", () -> updateRiftDistance(10));
        String riftCastLabel = w < 240 ? "CỔNG [H]" : "MỞ CỔNG [H]";
        addRenderableWidget(Button.builder(Component.literal(riftCastLabel), b -> cast("rift"))
                .bounds(x + w - 8 - castWidth, riftY, castWidth, compactButtonHeight()).build());

        int gap = 6;
        int actionWidth = (w - 22 - gap) / 2;
        int actionX = x + 8;
        boolean veryNarrow = w < 280;
        String trackingLabel = veryNarrow ? "TRUY VẾT" : "TRUY VẾT · 50s / CD 20s";
        String executionLabel = veryNarrow ? "DIỆT SÁT" : "DIỆT SÁT · CD 30s";
        String stealthLabel = veryNarrow ? "ẨN THÂN" : "ẨN THÂN · 100s / CD 50s";
        String restoreLabel = veryNarrow ? "HỒI PHỤC" : "HỒI PHỤC · 200s / CD 50s";
        addRenderableWidget(Button.builder(Component.literal(trackingLabel), b -> cast("tracking"))
                .bounds(actionX, y + compactOffset(171), actionWidth, compactButtonHeight()).build());
        addRenderableWidget(Button.builder(Component.literal(executionLabel), b -> cast("execution"))
                .bounds(actionX + actionWidth + gap, y + compactOffset(171), actionWidth, compactButtonHeight()).build());
        addRenderableWidget(Button.builder(Component.literal(stealthLabel), b -> cast("stealth"))
                .bounds(actionX, y + compactOffset(190), actionWidth, compactButtonHeight()).build());
        addRenderableWidget(Button.builder(Component.literal(restoreLabel), b -> cast("restore"))
                .bounds(actionX + actionWidth + gap, y + compactOffset(190), actionWidth, compactButtonHeight()).build());
        addRenderableWidget(Button.builder(Component.literal("QUAY LẠI SÁCH"), b ->
                        Minecraft.getInstance().gui.setScreen(new OmniBookScreen()))
                .bounds(x + (w - Math.min(116, w - 16)) / 2, y + compactOffset(213),
                        Math.min(116, w - 16), compactBackHeight()).build());
    }

    private void addCompactButton(int x, int y, int width, String label, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), button -> action.run())
                .bounds(x, y, width, compactButtonHeight()).build());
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
        int w = panelWidth();
        int h = panelHeight();
        g.fill(0, 0, width, height, 0xB9000000);
        if (compactLayout()) {
            renderCompact(g, x, y, w, h);
            super.extractRenderState(g, mouseX, mouseY, partialTick);
            return;
        }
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
        long now = Minecraft.getInstance().player == null ? 0L : Minecraft.getInstance().player.level().getGameTime();
        g.centeredText(font, Component.literal("TRUY VẾT: " + specialStatus(state("tracking"), state("tracking_ready"), now)
                        + "  ·  DIỆT SÁT: " + specialStatus(0L, state("execution_ready"), now)),
                width / 2, y + 259, MUTED);
        g.centeredText(font, Component.literal("ẨN THÂN: " + specialStatus(state("stealth"), state("stealth_ready"), now)
                        + "  ·  HỒI PHỤC: " + specialStatus(state("restore"), state("restore_ready"), now)),
                width / 2, y + 270, MUTED);
        g.centeredText(font, Component.literal("Diệt Sát không tác động tới bất kỳ người chơi nào."),
                width / 2, y + 281, MUTED);
        super.extractRenderState(g, mouseX, mouseY, partialTick);
    }


    private void renderCompact(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        panel(g, x, y, w, h, 0xFF101722, 0xFF1D2938, 0xFF53657C, 0xFF8194AB);
        boolean narrow = w < 270;
        g.centeredText(font, Component.literal("KỸ NĂNG ĐẶC BIỆT"), width / 2, y + compactOffset(10), ACCENT);
        String timeTitle = narrow ? "NGƯNG ĐỌNG: " + timeStopRadius + " BLOCK"
                : "NGƯNG ĐỌNG THỜI GIAN  ·  " + timeStopRadius + " BLOCK";
        g.centeredText(font, Component.literal(timeTitle), width / 2, y + compactOffset(32), TEXT);
        g.centeredText(font, Component.literal("Chỉnh bán kính · Kích hoạt [G]"), width / 2, y + compactOffset(45), MUTED);
        g.fill(x + 8, y + compactOffset(82), x + w - 8, y + compactOffset(83), 0xFF435268);
        String riftTitle = narrow ? "XÉ RÁCH: BLOCK " + riftDistance
                : "XÉ RÁCH KHÔNG GIAN  ·  BLOCK " + riftDistance;
        g.centeredText(font, Component.literal(riftTitle), width / 2, y + compactOffset(93), TEXT);
        g.centeredText(font, Component.literal("Chỉnh khoảng cách · Mở cổng [H]"), width / 2, y + compactOffset(106), MUTED);
        g.fill(x + 8, y + compactOffset(143), x + w - 8, y + compactOffset(144), 0xFF435268);

        long now = Minecraft.getInstance().player == null ? 0L : Minecraft.getInstance().player.level().getGameTime();
        String tracking = statusWord(state("tracking"), state("tracking_ready"), now);
        String execution = statusWord(0L, state("execution_ready"), now);
        String stealth = statusWord(state("stealth"), state("stealth_ready"), now);
        String restore = statusWord(state("restore"), state("restore_ready"), now);
        String lineOne = w < 190 ? "TRUY " + tracking + " · DIỆT " + execution
                : narrow ? "TRUY: " + tracking + " · DIỆT: " + execution
                : "TRUY VẾT: " + tracking + "  ·  DIỆT SÁT: " + execution;
        String lineTwo = w < 190 ? "ẨN " + stealth + " · HỒI " + restore
                : narrow ? "ẨN THÂN: " + stealth + " · HỒI PHỤC: " + restore
                : "ẨN THÂN: " + stealth + "  ·  HỒI PHỤC: " + restore;
        g.centeredText(font, Component.literal(lineOne), width / 2, y + compactOffset(145), MUTED);
        g.centeredText(font, Component.literal(lineTwo), width / 2, y + compactOffset(156), MUTED);
    }

    private String statusWord(long activeUntil, long readyAt, long now) {
        if (now < activeUntil) return "BẬT";
        if (now < readyAt) return "HỒI";
        return "SẴN";
    }

    private long state(String field) {
        var player = Minecraft.getInstance().player;
        if (player == null) return 0L;
        CultivationSkillState saved = player.getAttached(CultivationSkillState.TYPE);
        if (saved == null) saved = CultivationSkillState.DEFAULT;
        return switch (field) {
            case "tracking" -> saved.trackingEndsAt();
            case "tracking_ready" -> saved.trackingReadyAt();
            case "execution_ready" -> saved.executionReadyAt();
            case "stealth" -> saved.stealthEndsAt();
            case "stealth_ready" -> saved.stealthReadyAt();
            case "restore" -> saved.restorationEndsAt();
            case "restore_ready" -> saved.restorationReadyAt();
            default -> 0L;
        };
    }

    private String specialStatus(long activeUntil, long readyAt, long now) {
        if (now < activeUntil) return "BẬT " + clock(activeUntil - now);
        if (now < readyAt) return "HỒI " + clock(readyAt - now);
        return "SẴN SÀNG";
    }

    private static String clock(long ticks) {
        long seconds = Math.max(0L, (ticks + 19L) / 20L);
        return String.format(java.util.Locale.ROOT, "%02d:%02d", seconds / 60L, seconds % 60L);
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
