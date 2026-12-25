package vn.omnibook.item;

import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import vn.omnibook.OmniBookMod;
import vn.omnibook.data.OmniStorage;

/**
 * One page of the book storage, shown with the vanilla chest screen.
 * A screen holds at most 54 slots, so 128 slots are split into 54 + 54 + 20.
 */
public final class OmniStorageMenu extends AbstractContainerMenu {
    public static final int PAGES = 3;
    private static final int PAGE_SIZE = 54;

    private final ServerPlayer owner;
    private final SimpleContainer container;
    private final int offset;
    private final int usable;
    private final int size;
    private boolean loaded;

    public static void open(ServerPlayer player, int page) {
        player.openMenu(new SimpleMenuProvider(
                (containerId, inventory, user) -> new OmniStorageMenu(containerId, inventory, player, page),
                Component.literal("Kho Sách " + page + "/" + PAGES)));
    }

    private static int usableSlots(int page) {
        return Math.min(PAGE_SIZE, OmniStorage.SIZE - (page - 1) * PAGE_SIZE);
    }

    private OmniStorageMenu(int containerId, Inventory inventory, ServerPlayer owner, int page) {
        // Six rows for pages 1 and 2, three rows for the last 20 slots.
        super(usableSlots(page) > 27 ? MenuType.GENERIC_9x6 : MenuType.GENERIC_9x3, containerId);
        this.owner = owner;
        this.offset = (page - 1) * PAGE_SIZE;
        this.usable = usableSlots(page);
        int rows = usable > 27 ? 6 : 3;
        this.size = rows * 9;
        this.container = new SimpleContainer(size) {
            @Override
            public void setChanged() {
                super.setChanged();
                save();
            }
        };

        List<ItemStack> saved = OmniStorage.load(owner);
        for (int i = 0; i < size; i++) {
            container.setItem(i, i < usable ? saved.get(offset + i) : lockedMarker());
        }
        loaded = true;

        for (int i = 0; i < size; i++) {
            int number = i;
            addSlot(new Slot(container, number, 8 + (number % 9) * 18, 18 + (number / 9) * 18) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    // Storing the book itself would leave no way to open the storage again.
                    return number < usable && !stack.is(OmniBookMod.OMNI_BOOK);
                }

                @Override
                public boolean mayPickup(Player player) {
                    return number < usable;
                }
            });
        }
        addStandardInventorySlots(inventory, 8, 31 + rows * 18);
    }

    private static ItemStack lockedMarker() {
        ItemStack marker = new ItemStack(Items.BARRIER);
        marker.set(DataComponents.CUSTOM_NAME, Component.literal("Ô khóa"));
        return marker;
    }

    private void save() {
        // Skipped while filling the page, otherwise the unfilled slots would overwrite saved items.
        if (loaded) OmniStorage.save(owner, offset, container, usable);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem() || !slot.mayPickup(player)) return ItemStack.EMPTY;

        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < size) {
            if (!moveItemStackTo(stack, size, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, usable, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return original;
    }

    @Override
    public boolean stillValid(Player player) {
        return player == owner && owner.isAlive();
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        save();
    }
}
