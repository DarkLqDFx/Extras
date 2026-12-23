package work.lqdfxnet.lqdfxsextras.tweaks.tools;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import work.lqdfxnet.lqdfxsextras.Config;
import work.lqdfxnet.lqdfxsextras.lqdfxsextras;

@EventBusSubscriber
public class Tilling {

    @SubscribeEvent
    public static void useOnHoeEvent(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (!Config.ihuRadiusTillEnabled.get()) return;
        if (!Config.ihuUnTillEnabled.get()) return;

        Player player = event.getEntity();
        BlockHitResult hit = event.getHitVec();
        BlockPos pos = hit.getBlockPos();
        BlockState state = level.getBlockState(pos);

        ItemStack heldTool = player.getMainHandItem();
        boolean correctTool = ToolUtilities.isConfiguredTool(heldTool, Config.ihuTools.get());

        if (heldTool.isEmpty() || !correctTool || !player.isCrouching()) return;

        // Un Till Farmland
        if (state.getBlock() instanceof FarmlandBlock) {
            event.setCanceled(true);
            lqdfxsextras.queueServerWork(1, () -> {
                ToolUtilities.unTill(level, pos);
                player.swing(InteractionHand.MAIN_HAND, player.getMainHandItem().getInteractAnimation(), true);   // 26.3: swing() now takes a SwingAnimation
                heldTool.hurtAndBreak(1, player, player.getUsedItemHand());
                level.playSound(null, pos, SoundEvents.HOE_TILL.value(), SoundSource.BLOCKS, 1.0F, 0.8F);
            });
            return;
        }

        // Till farmland
        boolean tillable = ToolUtilities.canBeFarmland(level, heldTool, pos, hit.getDirection());
        boolean waterLogged = state.getValueOrElse(BlockStateProperties.WATERLOGGED, false);
        if (!tillable && !waterLogged) return;

        event.setCanceled(true);

        int radius = ToolUtilities.getTierRadius(heldTool.toString());
        int efficiencyLevel = ToolUtilities.checkEfficiency(heldTool, event.getLevel());
        if (efficiencyLevel >= 1 && efficiencyLevel <= 2) radius += efficiencyLevel;

        BlockState farmland = BuiltInRegistries.BLOCK.getValue(Identifier.parse("minecraft:farmland")).defaultBlockState();

        int tillCount = 0;
        for (int dx = -radius; dx <= radius; ++dx) {
            for (int dz = -radius; dz <= radius; ++dz) {
                BlockPos target = pos.offset(dx, 0, dz);
                //BlockState targetState = level.getBlockState(target);
                if (ToolUtilities.canBeFarmland(level, heldTool, target, hit.getDirection())) {
                    tillCount++;
                    lqdfxsextras.queueServerWork(1, () -> level.setBlock(target, farmland, Block.UPDATE_ALL));
                }
            }
        }

        player.swing(InteractionHand.MAIN_HAND, player.getMainHandItem().getInteractAnimation(), true);   // 26.3: swing() now takes a SwingAnimation
        if (tillCount >= 1) {
            heldTool.hurtAndBreak(tillCount, player, player.getUsedItemHand());
            level.playSound(null, pos, SoundEvents.HOE_TILL.value(), SoundSource.BLOCKS, 1.0F, 0.8F);
        }
    }
}
