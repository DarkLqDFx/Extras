package work.lqdfxnet.extras.item.chisel;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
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
        if ((oldState.is(ModTags.Blocks.CHISEL_BLACKLIST) && !player.isCreative())
                || oldState.is(blockItem.getBlock())                 // already that block
                || oldState.hasBlockEntity()                         // chests, furnaces… would spill/lose data
                || oldState.getDestroySpeed(level, pos) < 0          // bedrock, barriers
                || !level.mayInteract(player, pos)) {                // spawn protection
            return InteractionResult.FAIL;                           // blocks the offhand, no arm swing
        }

        if (level.isClientSide()) return InteractionResult.SUCCESS;

        // Clear the spot silently, so the place context targets it
        level.removeBlock(pos, false);

        BlockHitResult hit = new BlockHitResult(context.getClickLocation(), context.getClickedFace(), pos, context.isInside());
        BlockPlaceContext placeContext = new BlockPlaceContext(level, player, InteractionHand.OFF_HAND, offhandItem, hit);

        // Try to place
        if (blockItem.place(placeContext).consumesAction()) {
            // Success: drop the old block's loot
            if (!player.isCreative()) {
                Block.dropResources(oldState, level, pos, null, player, context.getItemInHand());
            }
            level.playSound(null, pos, SoundEvents.COPPER.hitSound().orElseThrow().value(), SoundSource.PLAYERS);
            context.getItemInHand().hurtAndBreak(1, player, context.getHand());
            return InteractionResult.SUCCESS;
        }

        // Failed: put the old block back, as if nothing happened
        level.setBlock(pos, oldState, Block.UPDATE_ALL);
        return InteractionResult.FAIL;
    }


}