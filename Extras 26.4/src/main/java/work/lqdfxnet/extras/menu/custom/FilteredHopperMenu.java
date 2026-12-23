package work.lqdfxnet.extras.menu.custom;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.extras.block.filteredhopper.FilteredHopperBlockEntity;
import work.lqdfxnet.extras.menu.ModMenuTypes;

/**
 * <p>Filtered Hopper screen: one ghost filter slot, one real item slot, and the player inventory.</p>
 *
 * <p>Ghost slot rules (it never holds or gives out real items):
 * <ul>
 *  <li> Click it holding an item: the filter becomes a copy of that item. Your item stays on the cursor.</li>
 *  <li> Click it with an empty cursor: the filter is cleared.</li>
 *  <li> Shift-clicking, dragging, number keys and double-click collecting all ignore it.</li>
 *  </ul></p>
 *
 * <p>The item slot only accepts items that match the filter, same rule as hoppers pushing in.</p>
 */
public class FilteredHopperMenu extends AbstractContainerMenu {

    public static final int FILTER_SLOT = 0;
    public static final int ITEM_SLOT = 1;
    private static final int INV_START = 2;       // player inventory: 27 main + 9 hotbar
    private static final int INV_END = INV_START + 36;

    private final Container filter;
    private final Container hopper;

    // Client side: opened by the server, contents arrive through normal slot syncing.
    public FilteredHopperMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(containerId, inventory, new SimpleContainer(1), new SimpleContainer(1));
    }

    // Server side: filter = the block entity's ghost filter container, hopper = the block entity
    public FilteredHopperMenu(int containerId, Inventory inventory, Container filter, Container hopper) {
        super(ModMenuTypes.FILTERED_HOPPER_MENU.get(), containerId);
        checkContainerSize(filter, 1);
        checkContainerSize(hopper, 1);
        this.filter = filter;
        this.hopper = hopper;
        hopper.startOpen(inventory.player);

        // Filter (ghost) slot - left box in the texture
        this.addSlot(new Slot(filter, 0, 62, 20, Slot.Section.CONTAINER) {
            @Override
            public boolean mayPlace(@NonNull ItemStack stack) {
                return false;   // handled in clicked(), never by normal placing
            }

            @Override
            public boolean mayPickup(@NonNull Player player) {
                return false;
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });

        // Real item slot - right box in the texture. Only items matching the filter.
        this.addSlot(new Slot(hopper, 0, 98, 20, Slot.Section.CONTAINER) {
            @Override
            public boolean mayPlace(@NonNull ItemStack stack) {
                return FilteredHopperBlockEntity.matches(FilteredHopperMenu.this.filter.getItem(0), stack);
            }
        });

        this.addStandardInventorySlots(inventory, 8, 51);
    }

    // Ghost slot handling
    @Override
    public void clicked(int slotIndex, int buttonNum, @NonNull ContainerInput input, @NonNull Player player) {
        if (slotIndex == FILTER_SLOT) {
            if (input == ContainerInput.PICKUP) {
                ItemStack carried = this.getCarried();
                this.slots.get(FILTER_SLOT).set(carried.isEmpty() ? ItemStack.EMPTY : carried.copyWithCount(1));
            }
            return;   // every other kind of click on the ghost slot does nothing
        }
        super.clicked(slotIndex, buttonNum, input, player);
    }

    // Keeps double-click collecting from treating the ghost slot as a source
    @Override
    public boolean canTakeItemForPickAll(@NonNull ItemStack carried, @NonNull Slot slot) {
        return slot.index != FILTER_SLOT && super.canTakeItemForPickAll(carried, slot);
    }

    // Keeps click-and-drag spreading from dropping items into the ghost slot
    @Override
    public boolean canDragTo(@NonNull Slot slot) {
        return slot.index != FILTER_SLOT && super.canDragTo(slot);
    }

    //Shift-click
    @Override
    public @NonNull ItemStack quickMoveStack(@NonNull Player player, int slotIndex) {
        if (slotIndex == FILTER_SLOT) return ItemStack.EMPTY;

        ItemStack clicked = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);
        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            clicked = stack.copy();
            if (slotIndex == ITEM_SLOT) {
                // Item slot -> player inventory
                if (!this.moveItemStackTo(stack, INV_START, INV_END, true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(stack, ITEM_SLOT, ITEM_SLOT + 1, false)) {
                // Player inventory -> item slot (refused unless it matches the filter)
                return ItemStack.EMPTY;
            }

            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return clicked;
    }

    @Override
    public boolean stillValid(@NonNull Player player) {
        return this.hopper.stillValid(player);
    }

    @Override
    public void removed(@NonNull Player player) {
        super.removed(player);
        this.hopper.stopOpen(player);
    }
}
