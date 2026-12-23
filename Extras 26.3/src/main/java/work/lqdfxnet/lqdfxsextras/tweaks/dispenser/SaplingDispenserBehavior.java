package work.lqdfxnet.lqdfxsextras.tweaks.dispenser;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.SaplingBlock;

/**
 * <p>Dispensers plant saplings (and mangrove propagules) in the block in front of them.
 * If the sapling can't be placed there (blocked, no valid soil), nothing happens:
 * the item stays in the dispenser and it just clicks.</p>
 *
 * <p>Items are matched by block class instead of the #saplings tag, because tags are not
 * loaded yet during common setup. Modded saplings that extend SaplingBlock are picked up too.</p>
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

    private static class PlaceBlockBehavior extends OptionalDispenseItemBehavior {
        @Override
        protected ItemStack execute(BlockSource source, ItemStack stack) {
            setSuccess(false);   // failed click unless planting works below

            if (stack.getItem() instanceof BlockItem blockItem) {
                Direction facing = source.state().getValue(DispenserBlock.FACING);
                BlockPos pos = source.pos().relative(facing);
                // Same trick vanilla uses for shulker boxes: place "downwards" onto the ground when there is some
                Direction against = source.level().isEmptyBlock(pos.below()) ? facing : Direction.UP;

                try {
                    // place() already uses up one item on success
                    setSuccess(blockItem.place(new DirectionalPlaceContext(source.level(), pos, facing, stack, against)).consumesAction());
                } catch (Exception ignored) {
                    // stays a failed click
                }
            }
            return stack;
        }
    }
}
