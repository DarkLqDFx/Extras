package work.lqdfxnet.lqdfxsextras.tweaks.dispenser;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;

import java.util.List;

/**
 * <p>Dispensers holding an axe strip logs, scrape copper and remove wax.</p>
 *
 * <p>26.3: AxeItem (and AxeItem.STRIPPABLES / getAxeStrippingState) was removed. Stripping, scraping and
 * wax-off are now one data-driven "block transformer" stored on the axe in the BLOCK_TRANSFORMER component
 * (data/minecraft/block_transformer/axe.json). We just ask the axe's transformer to do its thing, which also
 * plays the right sound/particles and damages the axe - exactly like a player using it.<p>
 **/
public class AxeItemDispenserBehavior {

    private static final List<Item> AXES = List.of(
            Items.WOODEN_AXE, Items.STONE_AXE, Items.COPPER_AXE, Items.IRON_AXE,
            Items.GOLDEN_AXE, Items.DIAMOND_AXE, Items.NETHERITE_AXE);

    public static void register() {
        DispenseItemBehavior behavior = new AxeBehavior();
        for (Item item : AXES) {
            DispenserBlock.registerBehavior(item, behavior);
        }
    }

    private static class AxeBehavior extends OptionalDispenseItemBehavior {
        @Override
        protected @NonNull ItemStack execute(BlockSource source, ItemStack stack) {
            ServerLevel level = source.level();
            Direction facing = source.state().getValue(DispenserBlock.FACING);
            BlockPos pos = source.pos().relative(facing);

            Holder<BlockTransformer> transformer = stack.get(DataComponents.BLOCK_TRANSFORMER);
            if (transformer == null) {
                setSuccess(false);
                return stack;
            }

            // Pretend the axe was right-clicked on the face of the block that points at the dispenser (no player).
            BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), facing.getOpposite(), pos, false);
            UseOnContext context = new UseOnContext(level, null, InteractionHand.MAIN_HAND, stack, hit) {};

            setSuccess(transformer.value().transformBlock(context).consumesAction());
            return stack;
        }
    }
}
