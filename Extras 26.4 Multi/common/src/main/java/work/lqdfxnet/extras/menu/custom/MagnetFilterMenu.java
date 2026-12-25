package work.lqdfxnet.extras.menu.custom;

import net.minecraft.core.NonNullList;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.extras.item.magnet.MagnetData;
import work.lqdfxnet.extras.item.magnet.MagnetFilter;
import work.lqdfxnet.extras.item.magnet.MagnetItem;
import work.lqdfxnet.extras.menu.ModMenuTypes;

import java.util.ArrayList;
import java.util.List;

/**
 * Tier 3 magnet filter: 9 ghost slots, a whitelist/blacklist switch and the player inventory.
 *
 * <p>The ghost slots never hold or give out real items (same rules as the Filtered Hopper):
 * <ul>
 *  <li> Click one holding an item: it becomes a copy of that item. Your item stays on the cursor.</li>
 *  <li> Click one with an empty cursor: it's cleared.</li>
 *  <li> Shift-click an item in your inventory: it's copied to the first free ghost slot.</li>
 * </ul></p>
 *
 * <p>Changes are saved on the magnet right away. The screen closes if the magnet leaves the hand it was opened from.</p>
 */
public class MagnetFilterMenu extends AbstractContainerMenu {

    public static final int SWITCH_MODE_BUTTON = 0;

    private final ItemStack magnet;
    private final InteractionHand hand;
    private final SimpleContainer filter;
    private final DataSlot whitelist;

    // Client side: opened by the server, contents arrive through normal slot syncing.
    public MagnetFilterMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, ItemStack.EMPTY, InteractionHand.MAIN_HAND);
    }

    public MagnetFilterMenu(int containerId, Inventory inventory, ItemStack magnet, InteractionHand hand) {
        super(ModMenuTypes.MAGNET_FILTER_MENU.get(), containerId);
        this.magnet = magnet;
        this.hand = hand;

        MagnetFilter saved = MagnetItem.getFilter(magnet);
        NonNullList<ItemStack> savedItems = saved.toList();
        this.filter = new SimpleContainer(savedItems.toArray(ItemStack[]::new));
        this.whitelist = this.addDataSlot(DataSlot.standalone());
        this.whitelist.set(saved.whitelist() ? 1 : 0);

        // Same places as the vanilla dispenser screen, which this uses as its background
        for (int slot = 0; slot < MagnetFilter.SIZE; slot++) {
            this.addSlot(new GhostSlot(this.filter, slot, 62 + slot % 3 * 18, 17 + slot / 3 * 18));
        }
        this.addStandardInventorySlots(inventory, 8, 84);
    }

    public boolean isWhitelist() {
        return this.whitelist.get() != 0;
    }

    private static boolean isGhost(int slotIndex) {
        return slotIndex >= 0 && slotIndex < MagnetFilter.SIZE;
    }

    private void setGhost(int slotIndex, ItemStack stack) {
        this.slots.get(slotIndex).set(stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1));
        this.save();
    }

    private void save() {
        if (this.magnet.isEmpty()) return;   // client side: the server saves it

        List<ItemStack> items = new ArrayList<>();
        for (int slot = 0; slot < MagnetFilter.SIZE; slot++) items.add(this.filter.getItem(slot));
        this.magnet.set(MagnetData.FILTER.get(), new MagnetFilter(ItemContainerContents.fromItems(items), this.isWhitelist()));
    }

    @Override
    public boolean clickMenuButton(@NonNull Player player, int buttonId) {
        if (buttonId != SWITCH_MODE_BUTTON) return false;
        this.whitelist.set(this.isWhitelist() ? 0 : 1);
        this.save();
        return true;
    }

    @Override
    public void clicked(int slotIndex, int buttonNum, @NonNull ContainerInput input, @NonNull Player player) {
        if (isGhost(slotIndex)) {
            if (input == ContainerInput.PICKUP) this.setGhost(slotIndex, this.getCarried());
            return;   // every other kind of click on a ghost slot does nothing
        }
        super.clicked(slotIndex, buttonNum, input, player);
    }

    // Keeps double-click collecting from treating the ghost slots as a source
    @Override
    public boolean canTakeItemForPickAll(@NonNull ItemStack carried, @NonNull Slot slot) {
        return !isGhost(slot.index) && super.canTakeItemForPickAll(carried, slot);
    }

    // Keeps click-and-drag spreading from dropping items into the ghost slots
    @Override
    public boolean canDragTo(@NonNull Slot slot) {
        return !isGhost(slot.index) && super.canDragTo(slot);
    }

    // Shift-click in the inventory: copy to the first free ghost slot. The real item stays where it is.
    @Override
    public @NonNull ItemStack quickMoveStack(@NonNull Player player, int slotIndex) {
        if (isGhost(slotIndex)) return ItemStack.EMPTY;

        ItemStack stack = this.slots.get(slotIndex).getItem();
        if (stack.isEmpty()) return ItemStack.EMPTY;

        int free = -1;
        for (int slot = 0; slot < MagnetFilter.SIZE; slot++) {
            ItemStack ghost = this.filter.getItem(slot);
            if (ItemStack.isSameItemSameComponents(ghost, stack)) return ItemStack.EMPTY;   // already listed
            if (free < 0 && ghost.isEmpty()) free = slot;
        }
        if (free >= 0) this.setGhost(free, stack);
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(@NonNull Player player) {
        return player.level().isClientSide() || !this.magnet.isEmpty() && player.getItemInHand(this.hand) == this.magnet;
    }

    // Changed only through clicked() and quickMoveStack(), never by normal placing
    private static class GhostSlot extends Slot {
        private GhostSlot(SimpleContainer container, int slot, int x, int y) {
            super(container, slot, x, y, Slot.Section.CONTAINER);
        }

        @Override
        public boolean mayPlace(@NonNull ItemStack stack) {
            return false;
        }

        @Override
        public boolean mayPickup(@NonNull Player player) {
            return false;
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }
}
