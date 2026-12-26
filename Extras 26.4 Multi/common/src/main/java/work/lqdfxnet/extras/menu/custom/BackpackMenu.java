package work.lqdfxnet.extras.menu.custom;

import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import work.lqdfxnet.extras.Lqdfxsextras;
import work.lqdfxnet.extras.item.backpack.BackpackType;
import work.lqdfxnet.extras.menu.ModMenuTypes;

import java.util.List;
import java.util.stream.Stream;

/**
 * Chest-style menu for a backpack, placed or as an item. While a backpack is open from the player's own inventory its
 * slot is locked, so it can't be moved, dropped or put inside itself.
 */
public class BackpackMenu extends AbstractContainerMenu {

    public static final int NO_LOCKED_SLOT = -1;

    // Greyed out in the empty special slots
    private static final Identifier SHULKER_BOX_ICON = Lqdfxsextras.id("container/slot/shulker_box");
    private static final List<Identifier> TOOL_ICONS = Stream.of("pickaxe", "axe", "shovel", "hoe", "sword")
            .map(tool -> Identifier.withDefaultNamespace("container/slot/" + tool)).toList();

    private final BackpackType type;
    private final Container backpack;
    private final int rows;
    private final DataSlot lockedSlot;

    // Client side: opened by the server, contents and the locked slot arrive through normal syncing.
    public static BackpackMenu basic(int containerId, Inventory inventory) {
        return forClient(BackpackType.BASIC, containerId, inventory);
    }

    public static BackpackMenu upgraded(int containerId, Inventory inventory) {
        return forClient(BackpackType.UPGRADED, containerId, inventory);
    }

    public static BackpackMenu ender(int containerId, Inventory inventory) {
        return forClient(BackpackType.ENDER, containerId, inventory);
    }

    // The client goes by the menu type to know which kind it is
    private static MenuType<BackpackMenu> menuType(BackpackType type) {
        return switch (type) {
            case BASIC -> ModMenuTypes.BACKPACK_MENU.get();
            case UPGRADED -> ModMenuTypes.UPGRADED_BACKPACK_MENU.get();
            case ENDER -> ModMenuTypes.ENDER_PACK_MENU.get();
        };
    }

    private static BackpackMenu forClient(BackpackType type, int containerId, Inventory inventory) {
        return new BackpackMenu(type, containerId, inventory, new SimpleContainer(type.slots()), NO_LOCKED_SLOT);
    }

    public BackpackMenu(BackpackType type, int containerId, Inventory inventory, Container backpack, int lockedInventorySlot) {
        super(menuType(type), containerId);
        this.type = type;
        this.backpack = backpack;
        this.rows = backpack.getContainerSize() / 9;
        this.lockedSlot = this.addDataSlot(DataSlot.standalone());
        this.lockedSlot.set(lockedInventorySlot);
        backpack.startOpen(inventory.player);

        // Same places as the vanilla chest screen
        for (int slot = 0; slot < backpack.getContainerSize(); slot++) {
            this.addSlot(new BackpackSlot(backpack, slot, 8 + slot % 9 * 18, 18 + slot / 9 * 18));
        }
        int inventoryTop = 18 + this.rows * 18 + 13;
        for (int slot = 9; slot < 36; slot++) {
            this.addSlot(new InventorySlot(inventory, slot, 8 + slot % 9 * 18, inventoryTop + (slot / 9 - 1) * 18));
        }
        for (int slot = 0; slot < 9; slot++) {
            this.addSlot(new InventorySlot(inventory, slot, 8 + slot * 18, inventoryTop + 58));
        }
    }

    public int getRowCount() {
        return this.rows;
    }

    /** Whether this slot of the player's inventory holds the backpack that's open. */
    public boolean isLocked(int inventorySlot) {
        return inventorySlot == this.lockedSlot.get();
    }

    // The number keys and the off hand key swap with a slot that may not even be under the mouse
    @Override
    public void clicked(int slotIndex, int buttonNum, @NonNull ContainerInput input, @NonNull Player player) {
        if (input == ContainerInput.SWAP && this.isLocked(buttonNum)) return;
        super.clicked(slotIndex, buttonNum, input, player);
    }

    @Override
    public @NonNull ItemStack quickMoveStack(@NonNull Player player, int slotIndex) {
        Slot slot = this.slots.get(slotIndex);
        if (!slot.hasItem()) return ItemStack.EMPTY;

        ItemStack stack = slot.getItem();
        ItemStack before = stack.copy();
        int backpackSlots = this.backpack.getContainerSize();
        boolean moved = slotIndex < backpackSlots
                ? this.moveItemStackTo(stack, backpackSlots, this.slots.size(), true)
                : this.moveIntoBackpack(stack);
        if (!moved) return ItemStack.EMPTY;

        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return before;
    }

    // Shulker boxes and tools go to their own slots first
    private boolean moveIntoBackpack(ItemStack stack) {
        int firstSpecial = BackpackType.firstSpecialSlot();
        boolean moved = this.type.hasSpecialSlots() && this.moveItemStackTo(stack, firstSpecial, this.type.slots(), false);
        return !stack.isEmpty() && this.moveItemStackTo(stack, 0, firstSpecial, false) || moved;
    }

    @Override
    public boolean stillValid(@NonNull Player player) {
        return this.backpack.stillValid(player);
    }

    @Override
    public void removed(@NonNull Player player) {
        super.removed(player);
        this.backpack.stopOpen(player);
    }

    private class BackpackSlot extends Slot {
        private BackpackSlot(Container container, int slot, int x, int y) {
            super(container, slot, x, y, Slot.Section.CONTAINER);
        }

        @Override
        public boolean mayPlace(@NonNull ItemStack stack) {
            return BackpackMenu.this.type.canHold(this.getContainerSlot(), stack);
        }

        @Override
        public @Nullable Identifier getNoItemIcon() {
            int slot = this.getContainerSlot();
            if (BackpackType.isShulkerSlot(slot)) return SHULKER_BOX_ICON;
            if (BackpackType.isToolSlot(slot)) return TOOL_ICONS.get(slot % 9 - 4);
            return super.getNoItemIcon();
        }
    }

    private class InventorySlot extends Slot {
        private final int inventorySlot;

        private InventorySlot(Inventory inventory, int slot, int x, int y) {
            super(inventory, slot, x, y, slot < 9 ? Slot.Section.HOTBAR : Slot.Section.INVENTORY);
            this.inventorySlot = slot;
        }

        @Override
        public boolean mayPickup(@NonNull Player player) {
            return !BackpackMenu.this.isLocked(this.inventorySlot);
        }

        @Override
        public boolean mayPlace(@NonNull ItemStack stack) {
            return !BackpackMenu.this.isLocked(this.inventorySlot);
        }
    }
}
