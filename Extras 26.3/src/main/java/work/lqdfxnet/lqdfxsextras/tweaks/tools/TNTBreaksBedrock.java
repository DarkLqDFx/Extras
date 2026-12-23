package work.lqdfxnet.lqdfxsextras.tweaks.tools;


import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import work.lqdfxnet.lqdfxsextras.Config;

import java.util.function.Consumer;

import static net.minecraft.world.level.block.Block.UPDATE_CLIENTS;

@EventBusSubscriber
public class TNTBreaksBedrock {

    @SubscribeEvent
    public static void tntBreaksBedrock(ExplosionEvent.Detonate event) {
        if (!Config.imsTNTBreaksEnable.get()) return;
        if (event.getLevel().isClientSide()) return;
        if (!(event.getExplosion().getDirectSourceEntity() instanceof PrimedTnt)) return;

        Level level = event.getLevel();
        Vec3 center = event.getExplosion().center();
        int radius = Config.imsTNTBreakRadius.getAsInt(); // Configurable Radius!!!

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
