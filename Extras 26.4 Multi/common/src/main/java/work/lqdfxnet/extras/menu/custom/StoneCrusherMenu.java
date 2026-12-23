package work.lqdfxnet.extras.menu.custom;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.extras.block.stonecrusher.StoneCrusherBlockEntity;
import work.lqdfxnet.extras.menu.ModMenuTypes;


public class StoneCrusherMenu extends AbstractContainerMenu {
    private final Container crusher;
    private final ContainerData data;

    // Client side: contents and progress arrive through normal slot and data syncing.
    public StoneCrusherMenu(int pContainerId, Inventory inv) {
        this(pContainerId, inv, new SimpleContainer(StoneCrusherBlockEntity.SLOTS), new SimpleContainerData(4));
    }

    // Server side: crusher = the Stone Crusher block entity.
    public StoneCrusherMenu(int pContainerId, Inventory inv, Container crusher, ContainerData data) {
        super(ModMenuTypes.STONE_CRUSHER_MENU.get(), pContainerId);
        checkContainerSize(crusher, StoneCrusherBlockEntity.SLOTS);
        checkContainerDataCount(data, 4);

        this.crusher = crusher;
        this.data = data;

        addStandardInventorySlots(inv, 8, 84);   // main inventory, then hotbar

        this.addSlot(new Slot(crusher, StoneCrusherBlockEntity.SLOT_CRUSH, 26, 18, Slot.Section.INPUT));
        // Fuel slot: only accepts things that burn in a furnace
        this.addSlot(new Slot(crusher, StoneCrusherBlockEntity.SLOT_FUEL, 26, 54, Slot.Section.FUEL) {
            @Override
            public boolean mayPlace(@NonNull ItemStack stack) {
                return StoneCrusherBlockEntity.isFuel(stack);
            }
        });

        // Output slots (4 columns x 3 rows). Hopper access is a separate thing, see StoneCrusherBlockEntity
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 4; col++) {
                int index = row * 4 + col;
                addSlot(new Slot(crusher, StoneCrusherBlockEntity.FIRST_OUTPUT_SLOT + index,
                        80 + col * 18, 18 + row * 18, Slot.Section.RESULT){
                    @Override
                    public boolean mayPlace(@NonNull ItemStack stack) { return false; }
                });
            }
        }
        addDataSlots(data);
    }

    public boolean isCrushing() { return data.get(0) > 0; }

    public boolean isLit() { return data.get(2) > 0; }

    // Height in pixels of the flame to draw (0-14), shrinking as the fuel burns down
    public int getScaledFuelProgress() {
        int litTime = data.get(2);
        int litDuration = data.get(3);
        int flamePixelSize = 14;

        return litDuration != 0 ? Math.max(1, litTime * flamePixelSize / litDuration) : 0;
    }

    public int getScaledArrowProgress() {
        int progress = data.get(0);
        int maxProgress = data.get(1);
        int arrowPixelSize = 24;

        return maxProgress != 0 && progress != 0 ? arrowPixelSize * progress / maxProgress : 0;
    }

    private static final int HOTBAR_SLOT_COUNT = 9;
    private static final int PLAYER_INVENTORY_ROW_COUNT = 3;
    private static final int PLAYER_INVENTORY_COLUMN_COUNT = 9;
    private static final int PLAYER_INVENTORY_SLOT_COUNT = PLAYER_INVENTORY_COLUMN_COUNT * PLAYER_INVENTORY_ROW_COUNT;
    private static final int VANILLA_SLOT_COUNT = HOTBAR_SLOT_COUNT + PLAYER_INVENTORY_SLOT_COUNT;
    private static final int VANILLA_FIRST_SLOT_INDEX = 0;
    private static final int TE_INVENTORY_FIRST_SLOT_INDEX = VANILLA_FIRST_SLOT_INDEX + VANILLA_SLOT_COUNT;

    // THIS YOU HAVE TO DEFINE!
    private static final int TE_INVENTORY_SLOT_COUNT = 14;  // must be the number of slots you have!
    @Override
    public @NonNull ItemStack quickMoveStack(@NonNull Player playerIn, int pIndex) {
        Slot sourceSlot = slots.get(pIndex);
        if (sourceSlot == null || !sourceSlot.hasItem()) return ItemStack.EMPTY;  //EMPTY_ITEM
        ItemStack sourceStack = sourceSlot.getItem();
        ItemStack copyOfSourceStack = sourceStack.copy();

        // Check if the slot clicked is one of the vanilla container slots
        if (pIndex < VANILLA_FIRST_SLOT_INDEX + VANILLA_SLOT_COUNT) {
            // This is a vanilla container slot so merge the stack into the tile inventory
            if (!moveItemStackTo(sourceStack, TE_INVENTORY_FIRST_SLOT_INDEX, TE_INVENTORY_FIRST_SLOT_INDEX
                    + TE_INVENTORY_SLOT_COUNT, false)) {
                return ItemStack.EMPTY;  // EMPTY_ITEM
            }
        } else if (pIndex < TE_INVENTORY_FIRST_SLOT_INDEX + TE_INVENTORY_SLOT_COUNT) {
            // This is a TE slot so merge the stack into the players inventory
            if (!moveItemStackTo(sourceStack, VANILLA_FIRST_SLOT_INDEX, VANILLA_FIRST_SLOT_INDEX + VANILLA_SLOT_COUNT, false)) {
                return ItemStack.EMPTY;
            }
        } else {
            return ItemStack.EMPTY;
        }
        // If stack size == 0 (the entire stack was moved) set slot contents to null
        if (sourceStack.getCount() == 0) {
            sourceSlot.set(ItemStack.EMPTY);
        } else {
            sourceSlot.setChanged();
        }
        sourceSlot.onTake(playerIn, sourceStack);
        return copyOfSourceStack;
    }

    @Override
    public boolean stillValid(@NonNull Player pPlayer) {
        return this.crusher.stillValid(pPlayer);
    }
}
