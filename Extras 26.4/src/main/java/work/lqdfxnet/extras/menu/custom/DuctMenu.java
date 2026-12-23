package work.lqdfxnet.extras.menu.custom;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.extras.block.duct.DuctBlockEntity;
import work.lqdfxnet.extras.menu.ModMenuTypes;


// Duct screen: the duct's one slot plus the player inventory.
public class DuctMenu extends AbstractContainerMenu {

    private static final int DUCT_SLOTS = DuctBlockEntity.SLOTS;   // 1
    private static final int INV_START = DUCT_SLOTS;
    private static final int INV_END = INV_START + 36;            // 27 main + 9 hotbar

    private final Container duct;

    // Client side: contents arrive through normal slot syncing.
    public DuctMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(containerId, inventory, new SimpleContainer(DUCT_SLOTS));
    }

    // Server side: duct = the duct block entity.
    public DuctMenu(int containerId, Inventory inventory, Container duct) {
        super(ModMenuTypes.DUCT_MENU.get(), containerId);
        checkContainerSize(duct, DUCT_SLOTS);
        this.duct = duct;
        duct.startOpen(inventory.player);

        this.addSlot(new Slot(duct, 0, 80, 20, Slot.Section.CONTAINER));
        this.addStandardInventorySlots(inventory, 8, 51);
    }

    @Override
    public @NonNull ItemStack quickMoveStack(@NonNull Player player, int slotIndex) {
        ItemStack clicked = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);
        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            clicked = stack.copy();
            if (slotIndex < DUCT_SLOTS) {
                if (!this.moveItemStackTo(stack, INV_START, INV_END, true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(stack, 0, DUCT_SLOTS, false)) {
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
        return this.duct.stillValid(player);
    }

    @Override
    public void removed(@NonNull Player player) {
        super.removed(player);
        this.duct.stopOpen(player);
    }
}
