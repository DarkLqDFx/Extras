package work.lqdfxnet.lqdfxsextras.tweaks.dispenser;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.SaplingBlock;

/**
 * Dispensers plant saplings (and mangrove propagules) in the block in front of them.
 * If the sapling can't be placed there (blocked, no valid soil), it is dropped like normal.
 *
 * Items are matched by block class instead of the #saplings tag, because tags are not
 * loaded yet during common setup. Modded saplings that extend SaplingBlock are picked up too.
 */
public class SaplingDispenserBehavior {

    public static void register() {
        DispenseItemBehavior behavior = new PlaceBlockBehavior();
        for (Item item : BuiltInRegistries.ITEM) {
            if (item instanceof BlockItem blockItem && blockItem.getBlock() instanceof SaplingBlock) {
                DispenserBlock.registerBehavior(item, behavior);
            }
        }
    }

    private static class PlaceBlockBehavior extends DefaultDispenseItemBehavior {
        @Override
        protected ItemStack execute(BlockSource source, ItemStack stack) {
            if (stack.getItem() instanceof BlockItem blockItem) {
                Direction facing = source.state().getValue(DispenserBlock.FACING);
                BlockPos pos = source.pos().relative(facing);
                // Same trick vanilla uses for shulker boxes: place "downwards" onto the ground when there is some
                Direction against = source.level().isEmptyBlock(pos.below()) ? facing : Direction.UP;

                try {
                    if (blockItem.place(new DirectionalPlaceContext(source.level(), pos, facing, stack, against)).consumesAction()) {
                        return stack;   // place() already used up one item
                    }
                } catch (Exception ignored) {
                    // fall through to the normal drop
                }
            }
            return super.execute(source, stack);   // couldn't plant: eject the item as usual
        }
    }
}
