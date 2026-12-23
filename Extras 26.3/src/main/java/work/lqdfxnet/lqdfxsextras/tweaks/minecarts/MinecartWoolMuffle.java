package work.lqdfxnet.lqdfxsextras.tweaks.minecarts;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.level.Level;
import work.lqdfxnet.lqdfxsextras.Config;

/**
 * Minecarts rolling over a rail that sits on wool are quieter (or silent).
 * Client-side only: used by the minecart sound instance mixins.
 */
public final class MinecartWoolMuffle {
    private MinecartWoolMuffle() {}

    /** 1.0 = unchanged, 0.0 = silent. */
    public static float volumeFactor(AbstractMinecart minecart) {
        if (!Config.mmWoolEnabled.get() || !isOnWoolRail(minecart)) return 1.0F;
        return Config.mmWoolVolume.get().floatValue();
    }

    public static boolean isOnWoolRail(AbstractMinecart minecart) {
        Level level = minecart.level();
        BlockPos pos = minecart.blockPosition();
        // The cart's block position is the rail itself, or just above it on slopes/edges - check both.
        for (BlockPos check : new BlockPos[]{pos, pos.below()}) {
            if (level.getBlockState(check).is(BlockTags.RAILS)) {
                return level.getBlockState(check.below()).is(BlockTags.WOOL);
            }
        }
        return false;
    }
}
