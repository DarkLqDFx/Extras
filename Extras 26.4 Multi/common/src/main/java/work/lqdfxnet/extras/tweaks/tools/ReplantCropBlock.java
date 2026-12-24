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
import work.lqdfxnet.extras.Config;
import work.lqdfxnet.extras.Lqdfxsextras;

import static work.lqdfxnet.extras.Lqdfxsextras.debugInfo;

public class ReplantCropBlock {

    public static void initialize() {
        BlockCallback.Use.EVENT.register((player, level, hand, hitResult) -> {
            // The click comes in once per hand, so only harvest on the main hand
            if (level instanceof ServerLevel serverLevel && hand == InteractionHand.MAIN_HAND
                    && !player.isSpectator() && Config.ihuReplantEnabled.get()) {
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
        return switch (state.getBlock()) {
            case CropBlock crop -> crop.isMaxAge(state);
            case CocoaBlock _ -> state.getValue(CocoaBlock.AGE) == CocoaBlock.MAX_AGE;
            case NetherWartBlock _ -> state.getValue(NetherWartBlock.AGE) == NetherWartBlock.MAX_AGE;
            default -> false;
        };
    }

    private static void doHarvest(ServerLevel level, BlockState state, BlockPos origin) {
        Lqdfxsextras.queueServerWork(1, () -> {
            if (level.getBlockState(origin) != state) return;   // already harvested or broken
            int xp = level.getRandom().nextInt(3) + 1;
            level.destroyBlock(origin, true);
            level.addFreshEntity(new ExperienceOrb(level, origin.getX() + 0.5, origin.getY() + 0.5, origin.getZ() + 0.5, xp));
            level.setBlock(origin, getReplantState(state), Block.UPDATE_ALL);
        });
    }

    // The same crop at age 0. Cocoa keeps the side of the log it was on
    private static BlockState getReplantState(BlockState state) {
        return switch (state.getBlock()) {
            case CropBlock crop -> crop.getStateForAge(0);
            case CocoaBlock _ -> state.setValue(CocoaBlock.AGE, 0);
            case NetherWartBlock _ -> state.setValue(NetherWartBlock.AGE, 0);
            default -> state;
        };
    }
}
