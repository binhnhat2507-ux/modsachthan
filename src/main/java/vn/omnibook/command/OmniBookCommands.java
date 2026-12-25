package vn.omnibook.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import vn.omnibook.OmniBookMod;
import vn.omnibook.data.OmniBookState;
import vn.omnibook.data.OmniBookStateAccess;
import vn.omnibook.item.HudPause;
import vn.omnibook.item.OmniStorageMenu;
import vn.omnibook.skill.CultivationSkills;

public final class OmniBookCommands {
    private OmniBookCommands() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> registerCommands(dispatcher));
    }

    private static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("omnibook")
                .then(Commands.literal("set")
                        .then(Commands.literal("damage")
                                .then(Commands.argument("level", IntegerArgumentType.integer(1, 30))
                                        .executes(context -> setLevel(context.getSource().getPlayerOrException(), "damage", IntegerArgumentType.getInteger(context, "level")))))
                        .then(Commands.literal("speed")
                                .then(Commands.argument("level", IntegerArgumentType.integer(1, 5))
                                        .executes(context -> setLevel(context.getSource().getPlayerOrException(), "speed", IntegerArgumentType.getInteger(context, "level")))))
                        .then(Commands.literal("mining")
                                .then(Commands.argument("level", IntegerArgumentType.integer(1, 20))
                                        .executes(context -> setLevel(context.getSource().getPlayerOrException(), "mining", IntegerArgumentType.getInteger(context, "level"))))))
                .then(Commands.literal("cast")
                        .then(Commands.literal("damage").executes(context -> cast(context.getSource().getPlayerOrException(), "damage")))
                        .then(Commands.literal("speed").executes(context -> cast(context.getSource().getPlayerOrException(), "speed")))
                        .then(Commands.literal("mining").executes(context -> cast(context.getSource().getPlayerOrException(), "mining")))
                        .then(Commands.literal("shield").executes(context -> cast(context.getSource().getPlayerOrException(), "shield")))
                        .then(Commands.literal("timestop").executes(context -> { CultivationSkills.castTimeStop(context.getSource().getPlayerOrException()); return 1; }))
                        .then(Commands.literal("rift").executes(context -> {
                            CultivationSkills.castRift(context.getSource().getPlayerOrException());
                            return 1;
                        }))
                        .then(Commands.literal("tracking").executes(context -> { CultivationSkills.castTracking(context.getSource().getPlayerOrException()); return 1; }))
                        .then(Commands.literal("execution").executes(context -> { CultivationSkills.castExecution(context.getSource().getPlayerOrException()); return 1; }))
                        .then(Commands.literal("stealth").executes(context -> { CultivationSkills.castStealth(context.getSource().getPlayerOrException()); return 1; }))
                        .then(Commands.literal("restore").executes(context -> { CultivationSkills.castRestoration(context.getSource().getPlayerOrException()); return 1; }))
                        // Vietnamese-friendly aliases for the added skills.
                        .then(Commands.literal("truyvet").executes(context -> { CultivationSkills.castTracking(context.getSource().getPlayerOrException()); return 1; }))
                        .then(Commands.literal("dietsat").executes(context -> { CultivationSkills.castExecution(context.getSource().getPlayerOrException()); return 1; }))
                        .then(Commands.literal("anthan").executes(context -> { CultivationSkills.castStealth(context.getSource().getPlayerOrException()); return 1; }))
                        .then(Commands.literal("hoiphuc").executes(context -> { CultivationSkills.castRestoration(context.getSource().getPlayerOrException()); return 1; }))
                )
                .then(Commands.literal("skill")
                        .then(Commands.literal("timestop")
                                .then(Commands.argument("radius", IntegerArgumentType.integer(10, 50))
                                        .executes(context -> { CultivationSkills.setTimeStopRadius(context.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(context, "radius")); return 1; })))
                        .then(Commands.literal("rift")
                                .then(Commands.argument("distance", IntegerArgumentType.integer(1, 100))
                                        .executes(context -> { CultivationSkills.setRiftDistance(context.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(context, "distance")); return 1; }))))
                .then(Commands.literal("storage")
                        .then(Commands.argument("page", IntegerArgumentType.integer(1, OmniStorageMenu.PAGES))
                                .executes(context -> openStorage(context.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(context, "page")))))
                .then(Commands.literal("status").executes(context -> status(context.getSource().getPlayerOrException())))
        );
    }

    private static int setLevel(ServerPlayer player, String type, int value) {
        if (!hasBook(player)) return 0;
        OmniBookState state = OmniBookStateAccess.get(player);
        OmniBookState updated = switch (type) {
            case "damage" -> state.withDamageLevel(value);
            case "speed" -> state.withSpeedLevel(value);
            default -> state.withMiningLevel(value);
        };
        OmniBookStateAccess.set(player, updated);
        HudPause.show(player, "§b[Quyển Sách] §fĐã chọn " + label(type) + " §e x" + value);
        return 1;
    }

    private static int cast(ServerPlayer player, String type) {
        if (!hasBook(player)) return 0;
        OmniBookState state = OmniBookStateAccess.get(player);
        long now = OmniBookStateAccess.now(player);
        long activeUntil;
        long readyAt;
        OmniBookState updated;
        String title;
        switch (type) {
            case "damage" -> { activeUntil = state.damageEndsAt(); readyAt = state.damageReadyAt(); title = "Sát thương"; }
            case "speed" -> { activeUntil = state.speedEndsAt(); readyAt = state.speedReadyAt(); title = "Thân pháp"; }
            case "mining" -> { activeUntil = state.miningEndsAt(); readyAt = state.miningReadyAt(); title = "Khai thác"; }
            default -> { activeUntil = state.shieldEndsAt(); readyAt = state.shieldReadyAt(); title = "Bảo hộ"; }
        }

        if (now < activeUntil) {
            HudPause.show(player, "§e" + title + " đang hoạt động. Còn " + seconds(activeUntil - now) + " giây.");
            return 0;
        }
        if (now < readyAt) {
            HudPause.show(player, "§c" + title + " đang hồi chiêu: " + seconds(readyAt - now) + " giây.");
            return 0;
        }

        updated = switch (type) {
            case "damage" -> state.startDamage(now);
            case "speed" -> state.startSpeed(now);
            case "mining" -> state.startMining(now);
            default -> state.startShield(now);
        };
        OmniBookStateAccess.set(player, updated);
        int level = switch (type) {
            case "damage" -> state.damageLevel();
            case "speed" -> state.speedLevel();
            case "mining" -> state.miningLevel();
            default -> 0;
        };
        String suffix = level > 0 ? " x" + level : "";
        int duration = type.equals("shield") ? 200 : 500;
        HudPause.show(player, "§a✦ " + title + suffix + " đã kích hoạt trong " + duration + " giây!");
        return 1;
    }

    private static int openStorage(ServerPlayer player, int page) {
        if (!hasBook(player)) return 0;
        OmniStorageMenu.open(player, page);
        return 1;
    }

    private static boolean hasBook(ServerPlayer player) {
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            if (player.getInventory().getItem(slot).is(OmniBookMod.OMNI_BOOK)) return true;
        }
        HudPause.show(player, "§cBạn cần có Quyển Sách Toàn Năng trong hành trang.");
        return false;
    }

    private static int status(ServerPlayer player) {
        OmniBookState s = OmniBookStateAccess.get(player);
        long now = OmniBookStateAccess.now(player);
        player.sendSystemMessage(Component.literal("§6===== QUYỂN SÁCH TOÀN NĂNG ====="));
        line(player, "Sát thương x" + s.damageLevel(), s.damageEndsAt(), s.damageReadyAt(), now);
        line(player, "Thân pháp x" + s.speedLevel(), s.speedEndsAt(), s.speedReadyAt(), now);
        line(player, "Khai thác x" + s.miningLevel(), s.miningEndsAt(), s.miningReadyAt(), now);
        line(player, "Bảo hộ", s.shieldEndsAt(), s.shieldReadyAt(), now);
        line(player, "Cận tử", s.nearDeathEndsAt(), s.nearDeathReadyAt(), now);
        player.sendSystemMessage(Component.literal(CultivationSkills.timeStopStatus(player)));
        player.sendSystemMessage(Component.literal(CultivationSkills.advancedSkillStatus(player, "tracking")));
        player.sendSystemMessage(Component.literal(CultivationSkills.advancedSkillStatus(player, "execution")));
        player.sendSystemMessage(Component.literal(CultivationSkills.advancedSkillStatus(player, "stealth")));
        player.sendSystemMessage(Component.literal(CultivationSkills.advancedSkillStatus(player, "restore")));
        return 1;
    }

    private static void line(ServerPlayer player, String label, long activeUntil, long readyAt, long now) {
        if (now < activeUntil) {
            player.sendSystemMessage(Component.literal("§a" + label + " §7- đang hoạt động: " + seconds(activeUntil - now) + "s"));
        } else if (now < readyAt) {
            player.sendSystemMessage(Component.literal("§c" + label + " §7- hồi chiêu: " + seconds(readyAt - now) + "s"));
        } else {
            player.sendSystemMessage(Component.literal("§f" + label + " §7- sẵn sàng"));
        }
    }

    private static long seconds(long ticks) {
        return Math.max(0, (ticks + 19) / 20);
    }

    private static String label(String type) {
        return switch (type) {
            case "damage" -> "Sát thương";
            case "speed" -> "Thân pháp";
            default -> "Khai thác";
        };
    }
}
