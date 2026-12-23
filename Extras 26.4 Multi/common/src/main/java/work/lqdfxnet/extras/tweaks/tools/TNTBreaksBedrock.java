package work.lqdfxnet.extras.tweaks.tools;


import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import work.lqdfxnet.extras.Config;

import java.util.function.Consumer;

import static net.minecraft.world.level.block.Block.UPDATE_CLIENTS;

public class TNTBreaksBedrock {

    public static void tntBreaksBedrock(ServerLevel level, @Nullable Entity directSource, Vec3 center) {
        if (!Config.imsTNTBreaksEnable.get()) return;
        if (!(directSource instanceof PrimedTnt)) return;

        int radius = Config.imsTNTBreakRadius.get(); // Configurable Radius!!!

        scanExplosionRadius(center, radius, pos -> {
            BlockState state = level.getBlockState(pos);
            if (state.is(Blocks.BEDROCK)) level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_NEIGHBORS | UPDATE_CLIENTS);
        });
    }

    public static void scanExplosionRadius( Vec3 center, int radius, Consumer<BlockPos> action) {

        BlockPos origin = BlockPos.containing(center);

        for (BlockPos pos : BlockPos.betweenClosed(
                origin.getX() - radius, origin.getY() - radius, origin.getZ() - radius,
                origin.getX() + radius, origin.getY() + radius, origin.getZ() + radius)) {

            if (pos.distSqr(origin) <= radius * radius) action.accept(pos);
        }
    }

}
