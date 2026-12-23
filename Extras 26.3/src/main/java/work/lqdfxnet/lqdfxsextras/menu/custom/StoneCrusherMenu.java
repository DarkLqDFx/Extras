package work.lqdfxnet.lqdfxsextras.menu.custom;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.lqdfxsextras.block.ModBlocks;
import work.lqdfxnet.lqdfxsextras.block.stonecrusher.StoneCrusherBlockEntity;
import work.lqdfxnet.lqdfxsextras.menu.ModMenuTypes;


public class StoneCrusherMenu extends AbstractContainerMenu {
    public final StoneCrusherBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    private static final int INPUT_SLOT_COUNT = StoneCrusherBlockEntity.INPUT_SLOTS;
    private static final int OUTPUT_SLOT_COUNT = StoneCrusherBlockEntity.OUTPUT_SLOTS;

    public StoneCrusherMenu(int pContainerId, Inventory inv, FriendlyByteBuf extraData) {
        this(pContainerId, inv, inv.player.level().getBlockEntity(extraData.readBlockPos()),
                new ItemStacksResourceHandler(INPUT_SLOT_COUNT),
                new ItemStacksResourceHandler(OUTPUT_SLOT_COUNT),
                new SimpleContainerData(4));
    }

    public StoneCrusherMenu(int pContainerId, Inventory inv, BlockEntity entity, ItemStacksResourceHandler inputHandler, ItemStacksResourceHandler outputHandler, ContainerData data) {
        super(ModMenuTypes.STONE_CRUSHER_MENU.get(), pContainerId);

        blockEntity = ((StoneCrusherBlockEntity) entity);
        this.level = inv.player.level();
        this.data = data;

        addPlayerInventory(inv);
        addPlayerHotbar(inv);

        this.addSlot(new ResourceHandlerSlot(inputHandler, inputHandler::set,0 ,26, 18));
        // Fuel slot: only accepts things that burn in a furnace
        this.addSlot(new ResourceHandlerSlot(inputHandler, inputHandler::set,1 ,26, 54) {
            @Override
            public boolean mayPlace(@NonNull ItemStack stack) {
                return stack.has(DataComponents.COOKING_FUEL);   // 26.3: fuelValues() was removed
            }
        });

        /*
          </p>--- Output slots (3 columns x 4 rows) ---</p>

          <p>Hopper-accessible via ModCapabilities, which exposes outputHandler
          directly. Nothing extra needed here for that - it's purely a
          registration-side concern, not a slot-side one.</p>
         */
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 4; col++) {
                int index = row * 4 + col;
                addSlot(new ResourceHandlerSlot(outputHandler, outputHandler::set, index,
                        80 + col * 18, 18 + row * 18){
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
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()),
                pPlayer, ModBlocks.STONE_CRUSHER_BLOCK.get());
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int i = 0; i < 3; ++i) {
            for (int l = 0; l < 9; ++l) {
                this.addSlot(new Slot(playerInventory, l + i * 9 + 9, 8 + l * 18, 84 + i * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int i = 0; i < 9; ++i) {
            this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 142));
        }
    }
}
