package vn.omnibook.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import vn.omnibook.data.OmniBookState;

/** Main OmniBook interface: high-contrast panels, readable labels and clearly grouped actions. */
public final class OmniBookScreen extends Screen {
    private static final int FRAME_WIDTH = 420;
    private static final int FRAME_HEIGHT = 252;

    private static final int TEXT = 0xFFF5F7FB;
    private static final int MUTED = 0xFFB8C4D5;
    private static final int GOLD = 0xFFFFD166;
    private static final int GREEN = 0xFF65D6A3;
    private static final int RED = 0xFFFF7B72;
    private static final int BLUE = 0xFF75C8FF;
    private static final int TEAL = 0xFF5AD1C8;
    private static final int PURPLE = 0xFFC6A0FF;

    private static final ItemStack DAMAGE_ICON = new ItemStack(Items.IRON_SWORD);
    private static final ItemStack SPEED_ICON = new ItemStack(Items.LEATHER_BOOTS);
    private static final ItemStack MINING_ICON = new ItemStack(Items.IRON_PICKAXE);
    private static final ItemStack SHIELD_ICON = new ItemStack(Items.SHIELD);

    private int damageLevel;
    private int speedLevel;
    private int miningLevel;

    public OmniBookScreen() {
        super(Component.literal("OmniBook — Sách Toàn Năng"));
        LocalPlayer player = Minecraft.getInstance().player;
        OmniBookState saved = player == null ? null : player.getAttached(OmniBookState.TYPE);
        damageLevel = saved == null ? 1 : saved.damageLevel();
        speedLevel = saved == null ? 1 : saved.speedLevel();
        miningLevel = saved == null ? 1 : saved.miningLevel();
    }

    private int frameX() { return Math.max(4, (width - FRAME_WIDTH) / 2); }
    private int frameY() { return Math.max(4, (height - FRAME_HEIGHT) / 2); }

    @Override
    protected void init() {
        int x = frameX();
        int y = frameY();

        // 2 × 2 skill layout: level controls are directly above each activation button.
        addLevelCardControls(x + 188, y + 58, "damage", 1, 30);
        addLevelCardControls(x + 304, y + 58, "speed", 1, 5);
        addLevelCardControls(x + 188, y + 130, "mining", 1, 20);
        addRenderableWidget(Button.builder(Component.literal("KÍCH HOẠT"), b -> send("omnibook cast shield"))
                .bounds(x + 309, y + 185, 98, 15).build());

        String[] labels = {"KHO 1", "KHO 2", "KHO 3", "TRẠNG THÁI", "HƯỚNG DẪN", "TU LUYỆN"};
        for (int index = 0; index < labels.length; index++) {
            final int page = index + 1;
            addRenderableWidget(Button.builder(Component.literal(labels[index]), b -> openPage(page))
                    .bounds(x + 10 + index * 67, y + 216, 63, 21).build());
        }
    }

    private void addLevelCardControls(int cardX, int cardY, String ability, int min, int max) {
        addRenderableWidget(Button.builder(Component.literal("−"), b -> change(ability, -1, min, max))
                .bounds(cardX + 8, cardY + 38, 24, 16).build());
        addRenderableWidget(Button.builder(Component.literal("+"), b -> change(ability, 1, min, max))
                .bounds(cardX + 76, cardY + 38, 24, 16).build());
        addRenderableWidget(Button.builder(Component.literal("KÍCH HOẠT"), b -> send("omnibook cast " + ability))
                .bounds(cardX + 5, cardY + 56, 98, 15).build());
    }

    private void openPage(int page) {
        switch (page) {
            case 1 -> send("omnibook storage 1");
            case 2 -> send("omnibook storage 2");
            case 3 -> send("omnibook storage 3");
            case 4 -> send("omnibook status");
            case 5 -> Minecraft.getInstance().gui.setScreen(new OmniBookInfoScreen());
            case 6 -> Minecraft.getInstance().gui.setScreen(new SkillConfigScreen());
            default -> { }
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xA9000000);
        drawBook(graphics);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    private void drawBook(GuiGraphicsExtractor g) {
        int x = frameX();
        int y = frameY();

        panel(g, x, y, FRAME_WIDTH, FRAME_HEIGHT,
                0xFF080D14, 0xFF111A26, 0xFF52657B, 0xFF8298B1);
        panel(g, x + 8, y + 8, FRAME_WIDTH - 16, 20,
                0xFF0A111B, 0xFF1B2939, 0xFF3B536D, 0xFF7087A0);
        g.text(font, Component.literal("OMNIBOOK  /  QUYỂN SÁCH TOÀN NĂNG"), x + 17, y + 14, GOLD);
        String shortcuts = "G  NGƯNG ĐỌNG     H  CỔNG";
        g.text(font, Component.literal(shortcuts), x + FRAME_WIDTH - 17 - font.width(shortcuts), y + 14, MUTED);

        panel(g, x + 8, y + 34, 166, 174,
                0xFF0C1420, 0xFF192536, 0xFF344B63, 0xFF5B7189);
        panel(g, x + 180, y + 34, 232, 174,
                0xFF0C1420, 0xFF192536, 0xFF344B63, 0xFF5B7189);

        drawProfile(g, x, y);
        g.text(font, Component.literal("NĂNG LỰC CHÍNH"), x + 190, y + 41, GOLD);
        drawSkillCard(g, x + 188, y + 58, DAMAGE_ICON, "SÁT THƯƠNG", damageLevel, 30,
                RED, "damage");
        drawSkillCard(g, x + 304, y + 58, SPEED_ICON, "THÂN PHÁP", speedLevel, 5,
                BLUE, "speed");
        drawSkillCard(g, x + 188, y + 130, MINING_ICON, "KHAI THÁC", miningLevel, 20,
                TEAL, "mining");
        drawShieldCard(g, x + 304, y + 130);
        g.text(font, Component.literal("Tay trái: rìu x3 · kiếm x10 · cuốc x3 · tự nhặt 6 block · quặng x10"),
                x + 12, y + 202, MUTED);
    }

    private void drawProfile(GuiGraphicsExtractor g, int x, int y) {
        LocalPlayer player = Minecraft.getInstance().player;
        g.text(font, Component.literal("HỒ SƠ NHÂN VẬT"), x + 18, y + 41, GOLD);
        if (player == null) return;

        String name = player.getName().getString();
        if (name.length() > 17) name = name.substring(0, 16) + "…";
        g.text(font, Component.literal(name), x + 18, y + 59, TEXT);
        String level = "CẤP " + player.experienceLevel;
        g.text(font, Component.literal(level), x + 164 - 12 - font.width(level), y + 59, GOLD);

        float maxHealth = Math.max(1.0F, player.getMaxHealth());
        float health = Math.max(0.0F, player.getHealth());
        drawStatRow(g, x + 17, y + 80, "MÁU", number(health) + " / " + number(maxHealth), RED);
        drawStatRow(g, x + 17, y + 101, "GIÁP", Integer.toString(player.getArmorValue()), BLUE);
        drawStatRow(g, x + 17, y + 122, "TỐC ĐỘ",
                Math.round(player.getAttributeValue(Attributes.MOVEMENT_SPEED) * 1000.0) + "%", TEAL);
        drawStatRow(g, x + 17, y + 143, "KINH NGHIỆM", Integer.toString(player.totalExperience), GREEN);

        OmniBookState state = currentState(player);
        long now = player.level().getGameTime();
        String status = state.nearDeathActive(now) ? "BẬT " + clock(state.nearDeathEndsAt() - now)
                : now < state.nearDeathReadyAt() ? "HỒI " + clock(state.nearDeathReadyAt() - now)
                : "SẴN SÀNG";
        int color = state.nearDeathActive(now) ? GREEN : now < state.nearDeathReadyAt() ? RED : MUTED;
        panel(g, x + 17, y + 171, 150, 23,
                0xFF101A27, 0xFF202F41, 0xFF3B536D, 0xFF5B7189);
        g.text(font, Component.literal("CẬN TỬ"), x + 23, y + 179, TEXT);
        g.text(font, Component.literal(status), x + 160 - font.width(status), y + 179, color);
    }

    private void drawStatRow(GuiGraphicsExtractor g, int x, int y, String label, String value, int accent) {
        panel(g, x, y, 148, 18, 0xFF101A27, 0xFF202F41, 0xFF344B63, 0xFF465D76);
        g.fill(x + 4, y + 4, x + 7, y + 14, accent);
        g.text(font, Component.literal(label), x + 13, y + 5, MUTED);
        g.text(font, Component.literal(value), x + 143 - font.width(value), y + 5, TEXT);
    }

    private void drawSkillCard(GuiGraphicsExtractor g, int x, int y, ItemStack icon, String title,
                               int level, int max, int accent, String ability) {
        cardBase(g, x, y, accent);
        g.item(icon, x + 7, y + 5);
        g.text(font, Component.literal(title), x + 27, y + 9, TEXT);
        String info = "LV " + level + "  ·  " + abilityStatus(ability).text();
        int infoColor = abilityStatus(ability).color();
        g.text(font, Component.literal(info), x + 7, y + 24, infoColor);
        drawMeter(g, x + 7, y + 34, 94, 4, level / (float) max, accent);
    }

    private void drawShieldCard(GuiGraphicsExtractor g, int x, int y) {
        cardBase(g, x, y, PURPLE);
        g.item(SHIELD_ICON, x + 7, y + 5);
        g.text(font, Component.literal("BẢO HỘ"), x + 27, y + 9, TEXT);
        g.text(font, Component.literal("200 GIÂY  ·  " + abilityStatus("shield").text()),
                x + 7, y + 24, abilityStatus("shield").color());
        drawMeter(g, x + 7, y + 34, 94, 4, 1.0F, PURPLE);
    }

    private record AbilityStatus(String text, int color) {}

    private AbilityStatus abilityStatus(String ability) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return new AbilityStatus("--", MUTED);
        OmniBookState state = currentState(player);
        long now = player.level().getGameTime();
        long end = switch (ability) {
            case "damage" -> state.damageEndsAt();
            case "speed" -> state.speedEndsAt();
            case "mining" -> state.miningEndsAt();
            default -> state.shieldEndsAt();
        };
        long ready = switch (ability) {
            case "damage" -> state.damageReadyAt();
            case "speed" -> state.speedReadyAt();
            case "mining" -> state.miningReadyAt();
            default -> state.shieldReadyAt();
        };
        if (now < end) return new AbilityStatus("BẬT " + clock(end - now), GREEN);
        if (now < ready) return new AbilityStatus("HỒI " + clock(ready - now), RED);
        return new AbilityStatus("SẴN SÀNG", GREEN);
    }

    private void cardBase(GuiGraphicsExtractor g, int x, int y, int accent) {
        panel(g, x, y, 108, 72, 0xFF101A27, 0xFF223247, 0xFF3B536D, 0xFF607891);
        g.fill(x + 5, y + 3, x + 103, y + 5, accent);
    }

    private void drawMeter(GuiGraphicsExtractor g, int x, int y, int w, int h, float progress, int color) {
        g.fill(x, y, x + w, y + h, 0xFF0B111A);
        int filled = Math.max(0, Math.min(w, Math.round(w * progress)));
        if (filled > 0) g.fill(x + 1, y + 1, x + filled - 1, y + h - 1, color);
    }

    private void panel(GuiGraphicsExtractor g, int x, int y, int w, int h,
                       int shadow, int fill, int border, int highlight) {
        g.fill(x, y, x + w, y + h, shadow);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, border);
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, fill);
        g.fill(x + 3, y + 3, x + w - 3, y + 4, highlight);
    }

    private static OmniBookState currentState(LocalPlayer player) {
        OmniBookState saved = player.getAttached(OmniBookState.TYPE);
        return saved == null ? OmniBookState.defaults() : saved;
    }

    private static String number(float value) {
        return Integer.toString((int) Math.ceil(value));
    }

    private static String clock(long ticks) {
        long seconds = Math.max(0L, (ticks + 19L) / 20L);
        return String.format(java.util.Locale.ROOT, "%02d:%02d", seconds / 60L, seconds % 60L);
    }

    private void change(String type, int delta, int min, int max) {
        switch (type) {
            case "damage" -> damageLevel = clamp(damageLevel + delta, min, max);
            case "speed" -> speedLevel = clamp(speedLevel + delta, min, max);
            case "mining" -> miningLevel = clamp(miningLevel + delta, min, max);
            default -> { return; }
        }
        send("omnibook set " + type + " " + getLevel(type));
    }

    private int getLevel(String type) {
        return switch (type) {
            case "damage" -> damageLevel;
            case "speed" -> speedLevel;
            default -> miningLevel;
        };
    }

    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private void send(String command) {
        if (minecraft != null && minecraft.player != null && minecraft.player.connection != null) {
            minecraft.player.connection.sendCommand(command);
        }
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
