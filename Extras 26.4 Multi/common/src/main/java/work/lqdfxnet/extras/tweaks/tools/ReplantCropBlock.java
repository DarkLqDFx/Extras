package work.lqdfxnet.extras.tweaks.tools;

import net.blay09.mods.balm.platform.event.callback.BlockCallback;
import net.blay09.mods.balm.platform.event.callback.InteractionEventResult;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import work.lqdfxnet.extras.Config;
import work.lqdfxnet.extras.Lqdfxsextras;

import static work.lqdfxnet.extras.Lqdfxsextras.debugInfo;

public class ReplantCropBlock {

    public static void initialize() {
        BlockCallback.Use.EVENT.register((player, level, hand, hitResult) -> {
            if (level instanceof ServerLevel serverLevel && !player.isSpectator()) {
                onCropHarvest(player, serverLevel, hitResult.getBlockPos());
            }
            return InteractionEventResult.DEFAULT;   // the normal click still happens
        });
    }

    private static void onCropHarvest(Player player, ServerLevel level, BlockPos origin) {
        BlockState state = level.getBlockState(origin);
        ItemStack tool = player.getMainHandItem();

        // Check if player is using a Configured Tool for area harvest/replant
        boolean correctTool = ToolUtilities.isConfiguredTool(tool, Config.ihuTools.get());
        int radius = correctTool ? ToolUtilities.getTierRadius(tool.toString()) : 0;

        if (state.getBlock() instanceof CropBlock || state.getBlock() instanceof CocoaBlock || state.getBlock() instanceof NetherWartBlock) {
            int replantCount = 0;
            if (isMature(state) && radius == 0) {
                debugInfo("Harvesting single crop block {} is mature!", state.getBlock());
                doHarvest(level, state, origin);
                replantCount++;
            } else if (radius >= 1) {
                for (int dx = -radius; dx <= radius; ++dx) {
                    for (int dz = -radius; dz <= radius; ++dz) {

                        BlockPos targetPos = origin.offset(dx, 0, dz);
                        BlockState targetState = level.getBlockState(targetPos);

                        if (isMature(targetState)) {
                            doHarvest(level, targetState, targetPos);
                            replantCount++;
                        }
                    }
                }
            }
            if (replantCount > 0) {
                player.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, true);
                if (!tool.isEmpty() && (tool.is(ItemTags.HOES)))
                    tool.hurtAndBreak(replantCount, player, player.getUsedItemHand());
            }
        }
    }

    private static boolean isMature(BlockState state) {
        IntegerProperty clickedAgeProp = ToolUtilities.getAgeProperty(state.getBlock());
        if (clickedAgeProp == null) return false;
        int clickedMaxAge = ToolUtilities.getMaxAge(state.getBlock());
        return state.getValue(clickedAgeProp) == clickedMaxAge;
    }

    private static void doHarvest(ServerLevel level, BlockState state, BlockPos origin) {
        Lqdfxsextras.queueServerWork(1, () -> {
            int xp = level.getRandom().nextInt(3) + 1;
            level.destroyBlock(origin, true);
            level.addFreshEntity(new ExperienceOrb(level, origin.getX() + 0.5, origin.getY() + 0.5, origin.getZ() + 0.5, xp));
            doReplanting(level, origin, getReplantState(state));
        });
    }

    private static void doReplanting(ServerLevel level, BlockPos pos, BlockState prevState) {
        Block block = prevState.getBlock();
        if (!(block instanceof CropBlock cropBlock)) return;
        BlockState newState = cropBlock.getStateForAge(0);
        level.setBlock(pos, newState, Block.UPDATE_ALL);
    }

    private static BlockState getReplantState(BlockState state) {
        if (state.getBlock() instanceof CocoaBlock) return state.setValue(CocoaBlock.AGE, 0);
        else if (state.getBlock() instanceof NetherWartBlock) return state.setValue(NetherWartBlock.AGE, 0);
        else if (state.getBlock() instanceof CropBlock) return state.setValue(ToolUtilities.getAgeProperty(state.getBlock()), 0);

        return state;
    }
}
