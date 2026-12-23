package work.lqdfxnet.lqdfxsextras.tweaks.tools;

import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import work.lqdfxnet.lqdfxsextras.lqdfxsextras;

import static work.lqdfxnet.lqdfxsextras.lqdfxsextras.debugInfo;

@EventBusSubscriber
public class MiningSpeed {

    /**
     *  The goal and intended effect of this class, is to make blocks
     *  that are not affected by Efficiency & Haste when using a Beacon
     *  Instant mineable. So anything that has a hardness >= 2.
     */

    @SubscribeEvent
    public static void onMiningSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        //ItemStack tool = player.getMainHandItem();
        //if (!tool.is(ItemTags.PICKAXES)) return;
        BlockState state = event.getState();
        BlockPos pos = event.getPosition().orElse(player.blockPosition());

        float base = event.getOriginalSpeed();
        float hardness = state.getDestroySpeed(player.level(), pos);
        if (hardness < 2) return;

        if (lqdfxsextras.debugDev()) {
            debugInfo("BlockState: " + state.getBlock().getName());
            debugInfo("BlockPos: " + pos);
            debugInfo("Base: " + base);
            debugInfo("Hardness: " + hardness);
        }

        MobEffectInstance haste = player.getEffect(MobEffects.HASTE);
        float speed = ToolUtilities.getBreakSpeed(haste, base, hardness);
        debugInfo("Speed: " + speed);
        event.setNewSpeed(speed);
    }

}
