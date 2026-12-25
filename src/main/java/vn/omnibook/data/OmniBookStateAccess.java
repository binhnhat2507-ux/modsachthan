package vn.omnibook.data;

import net.minecraft.server.level.ServerPlayer;

public final class OmniBookStateAccess {
    private OmniBookStateAccess() {}

    public static OmniBookState get(ServerPlayer player) {
        return player.getAttachedOrCreate(OmniBookState.TYPE, OmniBookState::defaults);
    }

    public static void set(ServerPlayer player, OmniBookState state) {
        player.setAttached(OmniBookState.TYPE, state);
    }

    public static long now(ServerPlayer player) {
        return player.level().getServer().overworld().getGameTime();
    }
}
