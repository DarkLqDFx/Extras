package work.lqdfxnet.extras.item.chisel;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.WorldlyContainerHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.extras.tag.ModTags;


public class ChiselItem extends Item {

    // Blocks harder than this can't be chiselled in survival
    private static final float MAX_HARDNESS = 4.0F;

    public ChiselItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NonNull InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        if (player == null) return InteractionResult.PASS;

        ItemStack offhandItem = player.getOffhandItem();
        if (!(offhandItem.getItem() instanceof BlockItem blockItem)) return InteractionResult.PASS;

        BlockPos pos = context.getClickedPos();
        BlockState oldState = level.getBlockState(pos);
        float hardness = oldState.getDestroySpeed(level, pos);
        boolean tooTough = oldState.is(ModTags.Blocks.CHISEL_BLACKLIST) || hardness > MAX_HARDNESS;
        if ((tooTough && !player.isCreative())
                || oldState.is(blockItem.getBlock())                 // already that block
                || oldState.hasBlockEntity()                         // chests, furnaces… would spill/lose data
                || oldState.getBlock() instanceof WorldlyContainerHolder // composter: an inventory without a block entity
                || hardness < 0                                      // bedrock, barriers
                || !level.mayInteract(player, pos)) {                // spawn protection
            return InteractionResult.FAIL;                           // blocks the offhand, no arm swing
        }

        if (level.isClientSide()) return InteractionResult.SUCCESS;

        // Clear the spot silently, so the place context targets it
        level.removeBlock(pos, false);

        BlockHitResult hit = new BlockHitResult(context.getClickLocation(), context.getClickedFace(), pos, context.isInside());
        BlockPlaceContext placeContext = new BlockPlaceContext(player, InteractionHand.OFF_HAND, offhandItem, hit);

        // Try to place
        if (blockItem.place(placeContext).consumesAction()) {
            // Success: drop the old block's loot
            if (!player.isCreative()) {
                Block.dropResources(oldState, level, pos, null, player, context.getItemInHand());
            }
            level.playSound(null, pos, SoundEvents.COPPER.hitSound().orElseThrow().value(), SoundSource.PLAYERS);
            context.getItemInHand().hurtAndBreak(durabilityCost(hardness), player, context.getHand());
            return InteractionResult.SUCCESS;
        }

        // Failed: put the old block back, as if nothing happened
        level.setBlock(pos, oldState, Block.UPDATE_ALL);
        return InteractionResult.FAIL;
    }

    // Harder blocks wear the Chisel more: under 2 costs 1, 2 to under 3 costs 2, 3 and up costs 3
    private static int durabilityCost(float hardness) {
        if (hardness < 2.0F) return 1;
        return hardness < 3.0F ? 2 : 3;
    }

}