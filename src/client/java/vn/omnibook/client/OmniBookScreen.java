package vn.omnibook.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import vn.omnibook.data.OmniBookState;

/** A compact control panel; actions are validated and executed on the logical server. */
public final class OmniBookScreen extends Screen {
    private int damageLevel;
    private int speedLevel;
    private int miningLevel;

    public OmniBookScreen() {
        super(Component.literal("Quyển Sách Toàn Năng"));
        // Read the saved levels once per opening. Doing this in init() would overwrite
        // the player's click with the old value before the server has synced it back.
        LocalPlayer player = Minecraft.getInstance().player;
        OmniBookState saved = player == null ? null : player.getAttached(OmniBookState.TYPE);
        damageLevel = saved == null ? 1 : saved.damageLevel();
        speedLevel = saved == null ? 1 : saved.speedLevel();
        miningLevel = saved == null ? 1 : saved.miningLevel();
    }

    @Override
    protected void init() {
        // 300x148 fits the smallest scaled window (320x240).
        int left = this.width / 2 - 150;
        int y = Math.max(4, this.height / 2 - 74);
        addLabel("QUYỂN SÁCH TOÀN NĂNG", left, y, 300);

        addAbilityRow(left, y + 28, "SỨC MẠNH", "damage", 1, 10, damageLevel);
        addAbilityRow(left, y + 52, "THÂN PHÁP", "speed", 1, 5, speedLevel);
        addAbilityRow(left, y + 76, "KHAI THÁC", "mining", 1, 20, miningLevel);

        addRenderableWidget(Button.builder(Component.literal("BẢO HỘ · 200 GIÂY"),
                        b -> send("omnibook cast shield"))
                .bounds(left, y + 102, 180, 20).build());
        addRenderableWidget(Button.builder(Component.literal("TRẠNG THÁI"), b -> send("omnibook status"))
                .bounds(left + 186, y + 102, 114, 20).build());
        addRenderableWidget(Button.builder(Component.literal("ĐÓNG SÁCH"), b -> onClose())
                .bounds(left + 90, y + 128, 120, 20).build());
    }

    private void addLabel(String text, int x, int y, int width) {
        Button label = Button.builder(Component.literal(text), b -> {}).bounds(x, y, width, 20).build();
        label.active = false;
        addRenderableWidget(label);
    }

    private void addAbilityRow(int left, int y, String label, String command, int min, int max, int value) {
        addLabel(label, left, y, 90);
        addRenderableWidget(Button.builder(Component.literal("−"), b -> change(command, -1, min, max))
                .bounds(left + 94, y, 22, 20).build());
        addLabel("x" + value, left + 120, y, 40);
        addRenderableWidget(Button.builder(Component.literal("+"), b -> change(command, 1, min, max))
                .bounds(left + 164, y, 22, 20).build());
        addRenderableWidget(Button.builder(Component.literal("KÍCH HOẠT"), b -> send("omnibook cast " + command))
                .bounds(left + 190, y, 110, 20).build());
    }

    private void change(String type, int delta, int min, int max) {
        switch (type) {
            case "damage" -> damageLevel = clamp(damageLevel + delta, min, max);
            case "speed" -> speedLevel = clamp(speedLevel + delta, min, max);
            case "mining" -> miningLevel = clamp(miningLevel + delta, min, max);
        }
        send("omnibook set " + type + " " + getLevel(type));
        rebuildWidgets();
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
