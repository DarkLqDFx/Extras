package work.lqdfxnet.extras.tweaks.tools;

import net.blay09.mods.balm.platform.event.callback.BlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import work.lqdfxnet.extras.Config;

public class MiningSpeed {

    /**
     *  The goal and intended effect of this class, is to make blocks
     *  that are not affected by Efficiency & Haste when using a Beacon
     *  Instant mineable. So anything that has a hardness >= 2.
     */
    private static final float MIN_HARDNESS = 2;

    public static void initialize() {
        // Runs on the client and the server, and both have to get the same speed
        BlockCallback.DigSpeed.EVENT.register(MiningSpeed::onMiningSpeed);
    }

    // speed already includes the tool's Efficiency level and the normal Haste bonus. Only multiply it: on Fabric,
    // Balm passes the break progress per tick here instead of the speed
    private static float onMiningSpeed(BlockGetter level, BlockPos pos, BlockState state, Player player, float speed) {
        if (!isBoosted(level, pos, state, player)) return speed;

        return ToolUtilities.getBreakSpeed(player.getEffect(MobEffects.HASTE), speed, state.getDestroySpeed(level, pos));
    }

    /** True if this block gets the Haste boost with the tool in the player's hand. */
    public static boolean isBoosted(BlockGetter level, BlockPos pos, BlockState state, Player player) {
        return Config.imsEnable.get()
                && player.hasEffect(MobEffects.HASTE)
                && state.getDestroySpeed(level, pos) >= MIN_HARDNESS
                && ToolUtilities.isConfiguredTool(player.getMainHandItem(), Config.imsTools.get());
    }
}
