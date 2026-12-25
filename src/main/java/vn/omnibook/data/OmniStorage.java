package vn.omnibook.data;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import vn.omnibook.OmniBookMod;

/** The book's private 128-slot storage, saved with each player and kept after death. */
public final class OmniStorage {
    public static final int SIZE = 128;

    private static AttachmentType<List<ItemStack>> type;

    private OmniStorage() {}

    public static void register() {
        type = AttachmentRegistry.create(OmniBookMod.id("storage"), builder ->
                builder.persistent(ItemStack.OPTIONAL_CODEC.listOf())
                        .copyOnDeath());
    }

    /** Returns a private copy that always has exactly SIZE entries. */
    public static List<ItemStack> load(ServerPlayer player) {
        List<ItemStack> saved = player.getAttached(type);
        List<ItemStack> result = new ArrayList<>(SIZE);
        for (int i = 0; i < SIZE; i++) {
            result.add(saved != null && i < saved.size() ? saved.get(i).copy() : ItemStack.EMPTY);
        }
        return result;
    }

    /** Writes the first count slots of one page back, leaving the other pages alone. */
    public static void save(ServerPlayer player, int offset, Container page, int count) {
        List<ItemStack> all = load(player);
        for (int i = 0; i < count; i++) {
            all.set(offset + i, page.getItem(i).copy());
        }
        player.setAttached(type, List.copyOf(all));
    }
}
