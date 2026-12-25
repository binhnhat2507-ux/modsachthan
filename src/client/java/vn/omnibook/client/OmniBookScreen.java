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

/**
 * Main OmniBook interface: a compact two-page parchment book.
 * The screen is presentation-only; all gameplay changes still go through server commands.
 */
public final class OmniBookScreen extends Screen {
    private static final int BOOK_WIDTH = 312;
    private static final int BOOK_HEIGHT = 206;

    private static final int INK = 0xFF49301D;
    private static final int PAPER = 0xFFE9D3A7;
    private static final int PAPER_LIGHT = 0xFFF4E4C2;
    private static final int PAPER_DARK = 0xFFD5B783;
    private static final int GOLD = 0xFFB88335;
    private static final int GOLD_LIGHT = 0xFFE5BD69;
    private static final int LEATHER = 0xFF4A2918;
    private static final int LEATHER_DARK = 0xFF2B170F;
    private static final int GREEN = 0xFF477B35;
    private static final int RED = 0xFFB94A3A;
    private static final int BLUE = 0xFF3977A9;
    private static final int TEAL = 0xFF258A87;
    private static final int PURPLE = 0xFF7652A5;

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

    private int bookX() {
        return Math.max(4, (this.width - BOOK_WIDTH) / 2);
    }

    private int bookY() {
        return Math.max(4, (this.height - BOOK_HEIGHT) / 2);
    }

    @Override
    protected void init() {
        int x = bookX();
        int y = bookY();
        int rightX = x + 160;

        // Skill cards: minus/plus controls and activation buttons.
        addLevelCardControls(rightX + 6, y + 39, "damage", 1, 10);
        addLevelCardControls(rightX + 76, y + 39, "speed", 1, 5);
        addLevelCardControls(rightX + 6, y + 114, "mining", 1, 20);
        addRenderableWidget(Button.builder(Component.literal("KÍCH HOẠT"), b -> send("omnibook cast shield"))
                .bounds(rightX + 80, y + 169, 60, 17).build());

        // The six small page tabs preserve all existing entry points.
        int tabsX = x + 82;
        for (int page = 1; page <= 6; page++) {
            final int selectedPage = page;
            Button tab = Button.builder(Component.literal(Integer.toString(page)), b -> openPage(selectedPage))
                    .bounds(tabsX + (page - 1) * 22, y + 187, 19, 15).build();
            if (page == 1) tab.active = false;
            addRenderableWidget(tab);
        }
        addRenderableWidget(Button.builder(Component.literal("TU LUYỆN"), b -> openPage(7))
                .bounds(x + 12, y + 187, 64, 15).build());
    }

    private void addLevelCardControls(int cardX, int cardY, String ability, int min, int max) {
        addRenderableWidget(Button.builder(Component.literal("−"), b -> change(ability, -1, min, max))
                .bounds(cardX + 4, cardY + 25, 16, 16).build());
        addRenderableWidget(Button.builder(Component.literal("+"), b -> change(ability, 1, min, max))
                .bounds(cardX + 48, cardY + 25, 16, 16).build());
        addRenderableWidget(Button.builder(Component.literal("KÍCH HOẠT"), b -> send("omnibook cast " + ability))
                .bounds(cardX + 4, cardY + 55, 60, 17).build());
    }

    private void openPage(int page) {
        switch (page) {
            case 1 -> rebuildWidgets();
            case 2 -> send("omnibook storage 1");
            case 3 -> send("omnibook storage 2");
            case 4 -> send("omnibook storage 3");
            case 5 -> send("omnibook status");
            case 6 -> Minecraft.getInstance().gui.setScreen(new OmniBookInfoScreen());
            case 7 -> Minecraft.getInstance().gui.setScreen(new SkillConfigScreen());
            default -> { }
        }
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        drawBook(graphics);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    private void drawBook(GuiGraphicsExtractor g) {
        int x = bookX();
        int y = bookY();

        // Leather cover and the two parchment pages.
        panel(g, x, y, BOOK_WIDTH, BOOK_HEIGHT, LEATHER_DARK, LEATHER, GOLD, 0xFFB77A31);
        panel(g, x + 6, y + 6, 148, 178, PAPER_DARK, PAPER, GOLD, GOLD_LIGHT);
        panel(g, x + 158, y + 6, 148, 178, PAPER_DARK, PAPER, GOLD, GOLD_LIGHT);
        g.fill(x + 154, y + 8, x + 158, y + 182, 0xFF9C7041);
        g.fill(x + 155, y + 8, x + 157, y + 182, 0xFFB58B55);

        drawHeader(g, x + 13, y + 12, 134, "HỒ SƠ NHÂN VẬT");
        drawHeader(g, x + 165, y + 12, 134, "NĂNG LỰC");
        drawProfile(g, x, y);
        drawSkillCard(g, x + 166, y + 39, DAMAGE_ICON, "LỰC", damageLevel, 10,
                RED, "damage");
        drawSkillCard(g, x + 236, y + 39, SPEED_ICON, "TỐC ĐỘ", speedLevel, 5,
                BLUE, "speed");
        drawSkillCard(g, x + 166, y + 114, MINING_ICON, "ĐÀO", miningLevel, 20,
                TEAL, "mining");
        drawShieldCard(g, x + 236, y + 114);
        drawFooter(g, x, y);
    }

    private void drawProfile(GuiGraphicsExtractor g, int x, int y) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;

        // Initial-based portrait keeps the panel readable without requiring a custom skin texture.
        panel(g, x + 15, y + 40, 43, 45, GOLD, 0xFF76502E, GOLD_LIGHT, 0xFFFFE5A5);
        g.fill(x + 19, y + 44, x + 54, y + 81, 0xFF2E4D62);
        String name = player.getName().getString();
        String initial = name.isBlank() ? "?" : name.substring(0, 1).toUpperCase(java.util.Locale.ROOT);
        g.centeredText(this.font, Component.literal(initial), x + 36, y + 52, 0xFFFFE7AE);
        g.centeredText(this.font, Component.literal("PLAYER"), x + 36, y + 72, 0xFFE9D9B7);

        panel(g, x + 63, y + 42, 85, 27, PAPER_LIGHT, 0xFFD3B27D, GOLD, GOLD_LIGHT);
        String shownName = name.length() > 12 ? name.substring(0, 11) + "…" : name;
        centered(g, shownName, x + 105, y + 51, INK);
        panel(g, x + 63, y + 73, 85, 13, 0xFFD8E8BD, 0xFF9BB879, GREEN, 0xFFB5D58D);
        centered(g, "ĐÃ THỨC TỈNH", x + 105, y + 76, 0xFF315B29);

        float healthMax = Math.max(1.0F, player.getMaxHealth());
        float health = Math.max(0.0F, player.getHealth());
        drawStatRow(g, x + 15, y + 94, "HP", "MÁU", number(health) + " / " + number(healthMax), RED);
        drawStatRow(g, x + 15, y + 112, "AR", "GIÁP", Integer.toString(player.getArmorValue()), BLUE);
        drawStatRow(g, x + 15, y + 130, "SPD", "TỐC ĐỘ",
                Math.round(player.getAttributeValue(Attributes.MOVEMENT_SPEED) * 1000.0) + "%", TEAL);
        drawStatRow(g, x + 15, y + 148, "XP", "KINH NGHIỆM", "CẤP " + player.experienceLevel, GREEN);

        OmniBookState state = currentState(player);
        long now = player.level().getGameTime();
        String nearDeath = state.nearDeathActive(now) ? "ĐANG BẬT " + clock(state.nearDeathEndsAt() - now)
                : now < state.nearDeathReadyAt() ? "HỒI CHIÊU " + clock(state.nearDeathReadyAt() - now)
                : "SẴN SÀNG";
        int statusColor = state.nearDeathActive(now) ? GREEN : now < state.nearDeathReadyAt() ? RED : 0xFF56753B;
        panel(g, x + 15, y + 169, 133, 13, 0xFFE2C99B, 0xFFC6A36B, GOLD, GOLD_LIGHT);
        g.text(this.font, Component.literal("CẬN TỬ"), x + 20, y + 172, INK);
        String status = nearDeath;
        g.text(this.font, Component.literal(status), x + 145 - this.font.width(status), y + 172, statusColor);
    }

    private void drawStatRow(GuiGraphicsExtractor g, int x, int y, String icon, String label,
                             String value, int accent) {
        panel(g, x, y, 133, 16, 0xFFE2C99B, 0xFFD6B986, 0xFFC49B61, 0xFFE8CE9D);
        g.fill(x + 3, y + 3, x + 17, y + 13, accent);
        g.centeredText(this.font, Component.literal(icon), x + 10, y + 5, 0xFFFFFFFF);
        g.text(this.font, Component.literal(label), x + 22, y + 4, INK);
        g.text(this.font, Component.literal(value), x + 128 - this.font.width(value), y + 4, INK);
    }

    private void drawSkillCard(GuiGraphicsExtractor g, int x, int y, ItemStack icon, String title,
                               int level, int max, int accent, String command) {
        drawCardBase(g, x, y, accent);
        panel(g, x + 4, y + 5, 19, 18, accent, 0xFF39251A, 0xFFCEAE72, 0xFFFFE3A5);
        g.item(icon, x + 5, y + 6);
        g.text(this.font, Component.literal(title), x + 24, y + 10, INK);
        String levelText = "LV " + level;
        centered(g, levelText, x + 34, y + 28, INK);
        drawMeter(g, x + 5, y + 42, 58, 3, level / (float) max, accent);
        drawAbilityStatus(g, x, y, command);
    }

    private void drawShieldCard(GuiGraphicsExtractor g, int x, int y) {
        drawCardBase(g, x, y, PURPLE);
        panel(g, x + 4, y + 5, 19, 18, PURPLE, 0xFF39251A, 0xFFCEAE72, 0xFFFFE3A5);
        g.item(SHIELD_ICON, x + 5, y + 6);
        g.text(this.font, Component.literal("KHIÊN"), x + 24, y + 10, INK);
        centered(g, "200 GIÂY", x + 34, y + 28, INK);
        drawMeter(g, x + 5, y + 42, 58, 3, 1.0F, PURPLE);
        drawAbilityStatus(g, x, y, "shield");
    }

    private void drawCardBase(GuiGraphicsExtractor g, int x, int y, int accent) {
        panel(g, x, y, 68, 72, 0xFFC5A16B, PAPER_LIGHT, GOLD, GOLD_LIGHT);
        g.fill(x + 3, y + 3, x + 65, y + 4, accent);
    }

    private void drawAbilityStatus(GuiGraphicsExtractor g, int x, int y, String ability) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;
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
        String text;
        int color;
        if (now < end) {
            text = "BẬT " + clock(end - now);
            color = GREEN;
        } else if (now < ready) {
            text = "CD " + clock(ready - now);
            color = RED;
        } else {
            text = "SẴN SÀNG";
            color = GREEN;
        }
        centered(g, text, x + 34, y + 46, color);
    }

    private void drawFooter(GuiGraphicsExtractor g, int x, int y) {
        g.fill(x + 8, y + 185, x + 304, y + 186, 0xFFB78A4D);
        g.text(this.font, Component.literal("OMNIBOOK"), x + 236, y + 189, 0xFFE3C58D);
        g.text(this.font, Component.literal("ESC · ĐÓNG"), x + 236, y + 197, 0xFFB89460);
    }

    private void drawHeader(GuiGraphicsExtractor g, int x, int y, int width, String title) {
        panel(g, x, y, width, 21, LEATHER_DARK, LEATHER, GOLD, GOLD_LIGHT);
        centered(g, title, x + width / 2, y + 7, 0xFFFFD77A);
    }

    private void panel(GuiGraphicsExtractor g, int x, int y, int w, int h,
                       int shadow, int fill, int border, int highlight) {
        g.fill(x, y, x + w, y + h, shadow);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, border);
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, fill);
        g.fill(x + 3, y + 3, x + w - 3, y + 4, highlight);
    }

    private void drawMeter(GuiGraphicsExtractor g, int x, int y, int w, int h, float progress, int color) {
        g.fill(x, y, x + w, y + h, 0xFF725137);
        int filled = Math.max(0, Math.min(w, Math.round(w * progress)));
        if (filled > 0) g.fill(x + 1, y + 1, x + filled - 1, y + h - 1, color);
    }

    private void centered(GuiGraphicsExtractor g, String value, int centerX, int y, int color) {
        g.centeredText(this.font, Component.literal(value), centerX, y, color);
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
    public boolean isPauseScreen() {
        return false;
    }
}
