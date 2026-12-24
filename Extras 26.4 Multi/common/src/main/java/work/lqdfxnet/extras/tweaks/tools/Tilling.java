package work.lqdfxnet.extras.tweaks.tools;

import net.blay09.mods.balm.platform.event.callback.BlockCallback;
import net.blay09.mods.balm.platform.event.callback.InteractionEventResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import work.lqdfxnet.extras.Config;
import work.lqdfxnet.extras.Lqdfxsextras;

public class Tilling {

    public static void initialize() {
        BlockCallback.Use.EVENT.register(Tilling::useOnHoeEvent);
    }

    private static InteractionEventResult useOnHoeEvent(Player player, Level eventLevel, InteractionHand hand, BlockHitResult hit) {
        if (!(eventLevel instanceof ServerLevel level) || player.isSpectator()) return InteractionEventResult.DEFAULT;
        if (!Config.ihuTillEnabled.get()) return InteractionEventResult.DEFAULT;

        BlockPos pos = hit.getBlockPos();
        BlockState state = level.getBlockState(pos);

        ItemStack heldTool = player.getMainHandItem();
        boolean correctTool = ToolUtilities.isConfiguredTool(heldTool, Config.ihuTools.get());

        if (heldTool.isEmpty() || !correctTool || !player.isCrouching()) return InteractionEventResult.DEFAULT;

        // Un Till Farmland
        if (state.getBlock() instanceof FarmlandBlock) {
            Lqdfxsextras.queueServerWork(1, () -> {
                ToolUtilities.unTill(level, pos);
                player.swing(InteractionHand.MAIN_HAND, player.getMainHandItem().getInteractAnimation(), true);   // 26.3: swing() now takes a SwingAnimation
                heldTool.hurtAndBreak(1, player, player.getUsedItemHand());
                level.playSound(null, pos, SoundEvents.HOE_TILL.value(), SoundSource.BLOCKS, 1.0F, 0.8F);
            });
            return InteractionEventResult.FAIL;
        }

        // Till farmland
        boolean tillable = ToolUtilities.canBeFarmland(level, heldTool, pos, hit.getDirection());
        boolean waterLogged = state.getValueOrElse(BlockStateProperties.WATERLOGGED, false);
        if (!tillable && !waterLogged) return InteractionEventResult.DEFAULT;

        int radius = ToolUtilities.getTierRadius(heldTool.toString());
        // Any Efficiency level moves the hoe up one tier, never more. Netherite (7x7) reaches the 9x9 maximum
        if (ToolUtilities.checkEfficiency(heldTool, level) >= 1) radius++;

        BlockState farmland = BuiltInRegistries.BLOCK.getValue(Identifier.parse("minecraft:farmland")).defaultBlockState();

        int tillCount = 0;
        for (int dx = -radius; dx <= radius; ++dx) {
            for (int dz = -radius; dz <= radius; ++dz) {
                BlockPos target = pos.offset(dx, 0, dz);
                //BlockState targetState = level.getBlockState(target);
                if (ToolUtilities.canBeFarmland(level, heldTool, target, hit.getDirection())) {
                    tillCount++;
                    Lqdfxsextras.queueServerWork(1, () -> level.setBlock(target, farmland, Block.UPDATE_ALL));
                }
            }
        }

        player.swing(InteractionHand.MAIN_HAND, player.getMainHandItem().getInteractAnimation(), true);   // 26.3: swing() now takes a SwingAnimation
        if (tillCount >= 1) {
            heldTool.hurtAndBreak(tillCount, player, player.getUsedItemHand());
            level.playSound(null, pos, SoundEvents.HOE_TILL.value(), SoundSource.BLOCKS, 1.0F, 0.8F);
        }
        // FAIL = stop here, without the normal hoe use. The swing above already played
        return InteractionEventResult.FAIL;
    }
}
