package vn.omnibook.item;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import vn.omnibook.data.OmniBookStateAccess;

/** Shows an action-bar message and holds the HUD back for two seconds so it stays readable. */
public final class HudPause {
    private static final Map<UUID, Long> UNTIL = new ConcurrentHashMap<>();

    private HudPause() {}

    public static void show(ServerPlayer player, String text) {
        UNTIL.put(player.getUUID(), OmniBookStateAccess.now(player) + 40L);
        player.sendOverlayMessage(Component.literal(text));
    }

    static boolean isPaused(ServerPlayer player, long now) {
        long until = UNTIL.getOrDefault(player.getUUID(), 0L);
        // The upper bound ignores stale entries left over from another world.
        return now < until && until - now <= 40L;
    }
}
