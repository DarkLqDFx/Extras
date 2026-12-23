package work.lqdfxnet.extras.block;

import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.platform.capabilities.CommonCapabilities;
import net.blay09.mods.balm.platform.transfer.TransactionContext;
import net.blay09.mods.balm.platform.transfer.TransactionalItem;
import net.blay09.mods.balm.platform.transfer.TransactionalStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * Item storage of blocks that aren't a vanilla Container, which is how many storage mods expose their inventory.
 * Balm maps it to the item capability on NeoForge and to the Transfer API on Fabric.
 */
public final class ItemStorages {

    private ItemStorages() {
    }

    public static @Nullable TransactionalStorage<TransactionalItem> find(Level level, BlockPos pos, Direction side) {
        return Balm.capabilities().getCapability(level, pos, side, CommonCapabilities.ITEM_STORAGE);
    }

    /** Inserts as much of the stack as fits and returns what didn't. */
    public static ItemStack insert(TransactionalStorage<TransactionalItem> storage, ItemStack stack) {
        TransactionalItem item = TransactionalItem.of(stack);
        int toInsert = stack.getCount();
        int inserted;
        try (TransactionContext tx = TransactionContext.open()) {
            inserted = (int) storage.insert(item, toInsert, tx);
            tx.commit();
        }
        return inserted >= toInsert ? ItemStack.EMPTY : item.toStack(toInsert - inserted);
    }
}
