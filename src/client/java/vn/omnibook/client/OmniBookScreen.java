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

    private int frameWidth() { return Math.max(1, Math.min(FRAME_WIDTH, width - 12)); }
    private int frameHeight() { return Math.max(1, Math.min(FRAME_HEIGHT, height - 12)); }
    private int frameX() { return Math.max(0, (width - frameWidth()) / 2); }
    private int frameY() { return Math.max(0, (height - frameHeight()) / 2); }
    private boolean compactLayout() { return frameWidth() < FRAME_WIDTH || frameHeight() < FRAME_HEIGHT; }
    private boolean microLayout() { return frameWidth() < 280 || frameHeight() < 160; }
    private boolean shortMicroLayout() { return frameHeight() < 160; }
    private boolean ultraCompactLayout() { return frameHeight() < 210; }

    @Override
    protected void init() {
        int x = frameX();
        int y = frameY();
        if (microLayout()) {
            initMicro(x, y, frameWidth(), frameHeight());
            return;
        }
        if (ultraCompactLayout()) {
            initUltraCompact(x, y, frameWidth(), frameHeight());
            return;
        }
        if (compactLayout()) {
            initCompact(x, y, frameWidth(), frameHeight());
            return;
        }

        // Full-size layout for larger GUI resolutions.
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

    private void initCompact(int x, int y, int panelWidth, int panelHeight) {
        int profileWidth = Math.max(88, Math.round((panelWidth - 24) * 0.36F));
        int skillsX = x + 16 + profileWidth;
        int skillsWidth = x + panelWidth - 8 - skillsX;
        int cardWidth = Math.max(66, (skillsWidth - 18) / 2);
        int firstCardX = skillsX + 6;
        int secondCardX = firstCardX + cardWidth + 6;
        int firstY = y + 48;
        int secondY = y + 110;

        addCompactLevelControls(firstCardX, firstY, cardWidth, "damage", 1, 30);
        addCompactLevelControls(secondCardX, firstY, cardWidth, "speed", 1, 5);
        addCompactLevelControls(firstCardX, secondY, cardWidth, "mining", 1, 20);
        addRenderableWidget(Button.builder(Component.literal("DÙNG"), b -> send("omnibook cast shield"))
                .bounds(secondCardX + 4, secondY + 38, cardWidth - 8, 15).build());

        String[] labels = {"KHO 1", "KHO 2", "KHO 3", "TRẠNG THÁI", "HƯỚNG DẪN", "TU LUYỆN"};
        int gap = 4;
        int buttonWidth = (panelWidth - 28 - gap * 2) / 3;
        int navX = x + 8;
        int rowOneY = y + panelHeight - 48;
        int rowTwoY = y + panelHeight - 25;
        for (int index = 0; index < labels.length; index++) {
            final int page = index + 1;
            int row = index / 3;
            int col = index % 3;
            int bx = navX + col * (buttonWidth + gap);
            int by = row == 0 ? rowOneY : rowTwoY;
            String label = switch (index) {
                case 3 -> "TRẠNG THÁI";
                case 4 -> "HƯỚNG DẪN";
                case 5 -> "TU LUYỆN";
                default -> labels[index];
            };
            addRenderableWidget(Button.builder(Component.literal(label), b -> openPage(page))
                    .bounds(bx, by, buttonWidth, 19).build());
        }
    }



    private void initMicro(int x, int y, int panelWidth, int panelHeight) {
        boolean shortLayout = shortMicroLayout();
        int rowTop = y + (shortLayout ? 38 : 45);
        int rowStep = shortLayout ? 15 : 19;
        int controlHeight = shortLayout ? 10 : 12;
        int controlTop = shortLayout ? 1 : 3;
        int rowWidth = panelWidth - 14;
        addMicroLevelControls(x + 7, rowTop, rowWidth, "damage", 1, 30, controlTop, controlHeight);
        addMicroLevelControls(x + 7, rowTop + rowStep, rowWidth, "speed", 1, 5, controlTop, controlHeight);
        addMicroLevelControls(x + 7, rowTop + 2 * rowStep, rowWidth, "mining", 1, 20, controlTop, controlHeight);
        addMicroShieldControl(x + 7, rowTop + 3 * rowStep, rowWidth, controlTop, controlHeight);

        String[] labels = {"K1", "K2", "K3", "TT", "SỔ", "KN"};
        int gap = 4;
        int buttonHeight = shortLayout ? 12 : 14;
        int buttonWidth = (panelWidth - 28 - gap * 2) / 3;
        for (int index = 0; index < labels.length; index++) {
            final int page = index + 1;
            int row = index / 3;
            int col = index % 3;
            int bx = x + 8 + col * (buttonWidth + gap);
            int by = row == 0 ? y + panelHeight - 40 : y + panelHeight - 20;
            addRenderableWidget(Button.builder(Component.literal(labels[index]), b -> openPage(page))
                    .bounds(bx, by, buttonWidth, buttonHeight).build());
        }
    }

    private void addMicroLevelControls(int x, int y, int rowWidth, String ability, int min, int max,
                                       int buttonTop, int buttonHeight) {
        addRenderableWidget(Button.builder(Component.literal("−"), b -> change(ability, -1, min, max))
                .bounds(x + rowWidth - 71, y + buttonTop, 14, buttonHeight).build());
        addRenderableWidget(Button.builder(Component.literal("+"), b -> change(ability, 1, min, max))
                .bounds(x + rowWidth - 55, y + buttonTop, 14, buttonHeight).build());
        addRenderableWidget(Button.builder(Component.literal("DÙNG"), b -> send("omnibook cast " + ability))
                .bounds(x + rowWidth - 38, y + buttonTop, 34, buttonHeight).build());
    }

    private void addMicroShieldControl(int x, int y, int rowWidth, int buttonTop, int buttonHeight) {
        addRenderableWidget(Button.builder(Component.literal("DÙNG"), b -> send("omnibook cast shield"))
                .bounds(x + rowWidth - 38, y + buttonTop, 34, buttonHeight).build());
    }

    private void initUltraCompact(int x, int y, int panelWidth, int panelHeight) {
        int profileWidth = Math.max(88, Math.round((panelWidth - 24) * 0.36F));
        int skillsX = x + 16 + profileWidth;
        int skillsWidth = x + panelWidth - 8 - skillsX;
        int cardWidth = Math.max(66, (skillsWidth - 18) / 2);
        int contentHeight = Math.max(84, panelHeight - 80);
        int cardHeight = Math.max(32, (contentHeight - 18) / 2);
        int firstY = y + 43;
        int secondY = firstY + cardHeight + 4;
        int firstCardX = skillsX + 6;
        int secondCardX = firstCardX + cardWidth + 6;

        addUltraLevelControls(firstCardX, firstY, cardWidth, cardHeight, "damage", 1, 30);
        addUltraLevelControls(secondCardX, firstY, cardWidth, cardHeight, "speed", 1, 5);
        addUltraLevelControls(firstCardX, secondY, cardWidth, cardHeight, "mining", 1, 20);
        addRenderableWidget(Button.builder(Component.literal("DÙNG"), b -> send("omnibook cast shield"))
                .bounds(secondCardX + 3, secondY + cardHeight - 14, cardWidth - 6, 12).build());

        String[] labels = {"KHO 1", "KHO 2", "KHO 3", "TRẠNG THÁI", "HƯỚNG DẪN", "TU LUYỆN"};
        int buttonWidth = (panelWidth - 28 - 8) / 3;
        for (int index = 0; index < labels.length; index++) {
            final int page = index + 1;
            int row = index / 3;
            int col = index % 3;
            int bx = x + 8 + col * (buttonWidth + 4);
            int by = row == 0 ? y + panelHeight - 42 : y + panelHeight - 21;
            addRenderableWidget(Button.builder(Component.literal(labels[index]), b -> openPage(page))
                    .bounds(bx, by, buttonWidth, 16).build());
        }
    }

    private void addUltraLevelControls(int cardX, int cardY, int cardWidth, int cardHeight,
                                       String ability, int min, int max) {
        int buttonY = cardY + cardHeight - 14;
        addRenderableWidget(Button.builder(Component.literal("−"), b -> change(ability, -1, min, max))
                .bounds(cardX + 3, buttonY, 14, 12).build());
        addRenderableWidget(Button.builder(Component.literal("+"), b -> change(ability, 1, min, max))
                .bounds(cardX + 18, buttonY, 14, 12).build());
        addRenderableWidget(Button.builder(Component.literal("DÙNG"), b -> send("omnibook cast " + ability))
                .bounds(cardX + 33, buttonY, Math.max(25, cardWidth - 36), 12).build());
    }

    private void addCompactLevelControls(int cardX, int cardY, int cardWidth,
                                         String ability, int min, int max) {
        addRenderableWidget(Button.builder(Component.literal("−"), b -> change(ability, -1, min, max))
                .bounds(cardX + 3, cardY + 38, 16, 15).build());
        addRenderableWidget(Button.builder(Component.literal("+"), b -> change(ability, 1, min, max))
                .bounds(cardX + 21, cardY + 38, 16, 15).build());
        addRenderableWidget(Button.builder(Component.literal("DÙNG"), b -> send("omnibook cast " + ability))
                .bounds(cardX + 39, cardY + 38, Math.max(26, cardWidth - 42), 15).build());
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
        if (microLayout()) {
            drawMicroBook(g);
            return;
        }
        if (ultraCompactLayout()) {
            drawUltraCompactBook(g);
            return;
        }
        if (compactLayout()) {
            drawCompactBook(g);
            return;
        }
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




    private void drawMicroBook(GuiGraphicsExtractor g) {
        int x = frameX();
        int y = frameY();
        int fw = frameWidth();
        int fh = frameHeight();
        panel(g, x, y, fw, fh, 0xFF080D14, 0xFF111A26, 0xFF52657B, 0xFF8298B1);
        boolean shortLayout = shortMicroLayout();
        int titleHeight = shortLayout ? 18 : 22;
        int titleY = shortLayout ? 4 : 5;
        int profileY = shortLayout ? 25 : 31;
        int rowTop = shortLayout ? 38 : 45;
        int rowStep = shortLayout ? 15 : 19;
        int rowHeight = shortLayout ? 14 : 18;
        panel(g, x + 6, y + 5, fw - 12, titleHeight,
                0xFF0A111B, 0xFF1B2939, 0xFF3B536D, 0xFF7087A0);
        g.centeredText(font, Component.literal("OMNIBOOK"), x + fw / 2, y + titleY, GOLD);
        LocalPlayer player = Minecraft.getInstance().player;
        String profile = player == null ? "HỒ SƠ NHÂN VẬT"
                : player.getName().getString() + " · CẤP " + player.experienceLevel
                + " · HP " + number(player.getHealth()) + "/" + number(player.getMaxHealth());
        while (font.width(profile) > fw - 16 && profile.length() > 4) profile = profile.substring(0, profile.length() - 1);
        g.centeredText(font, Component.literal(profile), x + fw / 2, y + profileY, TEXT);
        drawMicroRow(g, x + 7, y + rowTop, fw - 14, rowHeight, "SÁT THƯƠNG", "damage", damageLevel, RED);
        drawMicroRow(g, x + 7, y + rowTop + rowStep, fw - 14, rowHeight, "THÂN PHÁP", "speed", speedLevel, BLUE);
        drawMicroRow(g, x + 7, y + rowTop + 2 * rowStep, fw - 14, rowHeight, "KHAI THÁC", "mining", miningLevel, TEAL);
        drawMicroRow(g, x + 7, y + rowTop + 3 * rowStep, fw - 14, rowHeight, "BẢO HỘ", "shield", 1, PURPLE);
    }

    private void drawMicroRow(GuiGraphicsExtractor g, int x, int y, int rowWidth, int rowHeight,
                              String title, String ability, int level, int accent) {
        panel(g, x, y, rowWidth, rowHeight, 0xFF101A27, 0xFF223247, 0xFF3B536D, 0xFF607891);
        g.fill(x + 3, y + 3, x + 5, y + rowHeight - 3, accent);
        int textY = y + (rowHeight <= 14 ? 3 : 5);
        g.text(font, Component.literal(title), x + 8, textY, TEXT);
        String stateText = ability.equals("shield") ? abilityStatus(ability).text().split(" ")[0]
                : "LV " + level + " · " + abilityStatus(ability).text().split(" ")[0];
        if (rowWidth >= 194) {
            g.text(font, Component.literal(stateText), x + Math.max(70, rowWidth - 145), textY,
                    abilityStatus(ability).color());
        }
    }

    private void drawUltraCompactBook(GuiGraphicsExtractor g) {
        int x = frameX();
        int y = frameY();
        int fw = frameWidth();
        int fh = frameHeight();
        int profileWidth = Math.max(88, Math.round((fw - 24) * 0.36F));
        int skillsX = x + 16 + profileWidth;
        int skillsWidth = x + fw - 8 - skillsX;
        int cardWidth = Math.max(66, (skillsWidth - 18) / 2);
        int contentHeight = Math.max(84, fh - 80);
        int cardHeight = Math.max(32, (contentHeight - 18) / 2);
        int firstCardX = skillsX + 6;
        int secondCardX = firstCardX + cardWidth + 6;
        int firstY = y + 43;
        int secondY = firstY + cardHeight + 4;

        panel(g, x, y, fw, fh, 0xFF080D14, 0xFF111A26, 0xFF52657B, 0xFF8298B1);
        panel(g, x + 7, y + 6, fw - 14, 22,
                0xFF0A111B, 0xFF1B2939, 0xFF3B536D, 0xFF7087A0);
        g.centeredText(font, Component.literal("OMNIBOOK  /  SÁCH TOÀN NĂNG"), x + fw / 2, y + 12, GOLD);
        panel(g, x + 7, y + 32, profileWidth, contentHeight,
                0xFF0C1420, 0xFF192536, 0xFF344B63, 0xFF5B7189);
        panel(g, skillsX, y + 32, skillsWidth, contentHeight,
                0xFF0C1420, 0xFF192536, 0xFF344B63, 0xFF5B7189);
        drawUltraProfile(g, x + 7, y + 32, profileWidth);
        g.text(font, Component.literal("NĂNG LỰC"), skillsX + 6, y + 35, GOLD);
        drawUltraSkillCard(g, firstCardX, firstY, cardWidth, cardHeight, "SÁT THƯƠNG", damageLevel, "damage", RED);
        drawUltraSkillCard(g, secondCardX, firstY, cardWidth, cardHeight, "THÂN PHÁP", speedLevel, "speed", BLUE);
        drawUltraSkillCard(g, firstCardX, secondY, cardWidth, cardHeight, "KHAI THÁC", miningLevel, "mining", TEAL);
        drawUltraSkillCard(g, secondCardX, secondY, cardWidth, cardHeight, "BẢO HỘ", 1, "shield", PURPLE);
    }

    private void drawUltraProfile(GuiGraphicsExtractor g, int x, int y, int panelWidth) {
        LocalPlayer player = Minecraft.getInstance().player;
        g.text(font, Component.literal("HỒ SƠ"), x + 5, y + 4, GOLD);
        if (player == null) return;
        String name = player.getName().getString();
        while (!name.isEmpty() && font.width(name) > panelWidth - 12) name = name.substring(0, name.length() - 1);
        g.text(font, Component.literal(name), x + 5, y + 17, TEXT);
        g.text(font, Component.literal("CẤP " + player.experienceLevel), x + 5, y + 29, GOLD);
        drawCompactStat(g, x + 5, y + 42, "HP", number(player.getHealth()) + "/" + number(player.getMaxHealth()), RED, panelWidth);
        drawCompactStat(g, x + 5, y + 54, "GIÁP", Integer.toString(player.getArmorValue()), BLUE, panelWidth);
        drawCompactStat(g, x + 5, y + 66, "TỐC", Integer.toString(Math.round(player.getAttributeValue(Attributes.MOVEMENT_SPEED) * 1000.0)) + "%", TEAL, panelWidth);
        drawCompactStat(g, x + 5, y + 78, "XP", Integer.toString(player.totalExperience), GREEN, panelWidth);
    }

    private void drawUltraSkillCard(GuiGraphicsExtractor g, int x, int y, int w, int h,
                                    String title, int level, String ability, int accent) {
        panel(g, x, y, w, h, 0xFF101A27, 0xFF223247, 0xFF3B536D, 0xFF607891);
        g.fill(x + 3, y + 2, x + w - 3, y + 4, accent);
        String shownTitle = w < 80 ? switch (ability) {
            case "damage" -> "SÁT TH.";
            case "speed" -> "TỐC ĐỘ";
            case "mining" -> "ĐÀO";
            default -> "BẢO HỘ";
        } : title;
        g.text(font, Component.literal(shownTitle), x + 5, y + 6, TEXT);
        String status = abilityStatus(ability).text().split(" ")[0];
        String info = ability.equals("shield") ? status : "LV " + level + " · " + status;
        g.text(font, Component.literal(info), x + 5, y + 17, abilityStatus(ability).color());
    }

    private void drawCompactBook(GuiGraphicsExtractor g) {
        int x = frameX();
        int y = frameY();
        int fw = frameWidth();
        int fh = frameHeight();
        int profileWidth = Math.max(88, Math.round((fw - 24) * 0.36F));
        int skillsX = x + 16 + profileWidth;
        int skillsWidth = x + fw - 8 - skillsX;
        int cardWidth = Math.max(66, (skillsWidth - 18) / 2);
        int firstCardX = skillsX + 6;
        int secondCardX = firstCardX + cardWidth + 6;
        int firstY = y + 48;
        int secondY = y + 110;

        panel(g, x, y, fw, fh, 0xFF080D14, 0xFF111A26, 0xFF52657B, 0xFF8298B1);
        panel(g, x + 7, y + 7, fw - 14, 24,
                0xFF0A111B, 0xFF1B2939, 0xFF3B536D, 0xFF7087A0);
        String title = "OMNIBOOK  /  SÁCH TOÀN NĂNG";
        g.centeredText(font, Component.literal(title), x + fw / 2, y + 15, GOLD);

        panel(g, x + 7, y + 34, profileWidth, 138,
                0xFF0C1420, 0xFF192536, 0xFF344B63, 0xFF5B7189);
        panel(g, skillsX, y + 34, skillsWidth, 138,
                0xFF0C1420, 0xFF192536, 0xFF344B63, 0xFF5B7189);
        drawCompactProfile(g, x + 7, y + 34, profileWidth);
        g.text(font, Component.literal("NĂNG LỰC"), skillsX + 7, y + 39, GOLD);
        drawCompactSkillCard(g, firstCardX, firstY, cardWidth, 58, DAMAGE_ICON,
                "SÁT THƯƠNG", damageLevel, "damage", RED);
        drawCompactSkillCard(g, secondCardX, firstY, cardWidth, 58, SPEED_ICON,
                "THÂN PHÁP", speedLevel, "speed", BLUE);
        drawCompactSkillCard(g, firstCardX, secondY, cardWidth, 58, MINING_ICON,
                "KHAI THÁC", miningLevel, "mining", TEAL);
        drawCompactSkillCard(g, secondCardX, secondY, cardWidth, 58, SHIELD_ICON,
                "BẢO HỘ", 1, "shield", PURPLE);
    }

    private void drawCompactProfile(GuiGraphicsExtractor g, int x, int y, int panelWidth) {
        LocalPlayer player = Minecraft.getInstance().player;
        g.text(font, Component.literal("HỒ SƠ"), x + 6, y + 7, GOLD);
        if (player == null) return;

        String name = player.getName().getString();
        int maxNameWidth = panelWidth - 12;
        while (!name.isEmpty() && font.width(name) > maxNameWidth) name = name.substring(0, name.length() - 1);
        g.text(font, Component.literal(name), x + 6, y + 22, TEXT);
        g.text(font, Component.literal("CẤP " + player.experienceLevel), x + 6, y + 35, GOLD);
        drawCompactStat(g, x + 6, y + 52, "MÁU", number(player.getHealth()) + "/" + number(player.getMaxHealth()), RED, panelWidth);
        drawCompactStat(g, x + 6, y + 69, "GIÁP", Integer.toString(player.getArmorValue()), BLUE, panelWidth);
        drawCompactStat(g, x + 6, y + 86, "TỐC", Integer.toString(Math.round(player.getAttributeValue(Attributes.MOVEMENT_SPEED) * 1000.0)) + "%", TEAL, panelWidth);
        drawCompactStat(g, x + 6, y + 103, "XP", Integer.toString(player.totalExperience), GREEN, panelWidth);

        OmniBookState state = currentState(player);
        long now = player.level().getGameTime();
        String status = state.nearDeathActive(now) ? "BẬT" : now < state.nearDeathReadyAt() ? "HỒI" : "SẴN SÀNG";
        g.text(font, Component.literal("CẬN TỬ: " + status), x + 6, y + 121,
                state.nearDeathActive(now) ? GREEN : now < state.nearDeathReadyAt() ? RED : MUTED);
    }

    private void drawCompactStat(GuiGraphicsExtractor g, int x, int y, String label,
                                 String value, int accent, int panelWidth) {
        g.fill(x, y + 3, x + 2, y + 11, accent);
        g.text(font, Component.literal(label), x + 5, y, MUTED);
        int valueX = x + panelWidth - 13 - font.width(value);
        g.text(font, Component.literal(value), Math.max(x + 28, valueX), y, TEXT);
    }

    private void drawCompactSkillCard(GuiGraphicsExtractor g, int x, int y, int w, int h,
                                      ItemStack icon, String title, int level, String ability, int accent) {
        panel(g, x, y, w, h, 0xFF101A27, 0xFF223247, 0xFF3B536D, 0xFF607891);
        g.fill(x + 4, y + 3, x + w - 4, y + 5, accent);
        g.item(icon, x + 4, y + 7);
        g.text(font, Component.literal(title), x + 22, y + 9, TEXT);
        AbilityStatus status = abilityStatus(ability);
        String shortStatus = status.text().split(" ")[0];
        String info = ability.equals("shield") ? shortStatus : "LV " + level + " · " + shortStatus;
        g.text(font, Component.literal(info), x + 5, y + 27, status.color());
        drawMeter(g, x + 5, y + 34, w - 10, 3,
                ability.equals("shield") ? 1.0F : level / (float) (ability.equals("damage") ? 30 : ability.equals("speed") ? 5 : 20), accent);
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
