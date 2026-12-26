package work.lqdfxnet.extras.item.buckets;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.NonNull;

/**
 * Dispensers can bucket and release villagers, zombie villagers and wandering traders.
 * The order (villager, cauldron, vanilla) is set in data/lqdfxsextras/dispense_behavior/empty_bucket.json.
 */
public class VillagerBucketDispenserBehavior {

    /** Empty bucket: scoop up a villager (or zombie villager, or wandering trader) standing in front of the dispenser. */
    public static class Scoop implements DispenseBehavior {
        public static final MapCodec<Scoop> MAP_CODEC = MapCodec.unit(new Scoop());

        @Override
        public DispenseResult execute(BlockSource source, @NonNull ItemStack stack) {
            ServerLevel level = source.level();
            BlockPos front = source.pos().relative(source.state().getValue(DispenserBlock.FACING));

            for (Mob mob : level.getEntitiesOfClass(Mob.class, new AABB(front))) {
                ItemStack filled = VillagerBucketData.bucketMob(mob);
                if (filled != null) {
                    level.playSound(null, front, VillagerBucketMob.of(mob).scoopSound(), SoundSource.BLOCKS, 1.0F, 1.0F);
                    // Removes one empty bucket; the filled one goes into the dispenser (or pops out if full)
                    return DispenseBehavior.consumeWithRemainder(source, stack, filled);
                }
            }
            return DispenseResult.failure();   // no villager: cauldron / fluid behavior
        }

        @Override
        public MapCodec<Scoop> codec() {
            return MAP_CODEC;
        }
    }

    /** Filled bucket: release the mob in front of the dispenser. */
    public static class Release implements DispenseBehavior {
        public static final MapCodec<Release> MAP_CODEC = MapCodec.unit(new Release());

        @Override
        public DispenseResult execute(BlockSource source, @NonNull ItemStack stack) {
            Direction facing = source.state().getValue(DispenserBlock.FACING);
            BlockPos front = source.pos().relative(facing);
            float yRot = facing.getAxis().isHorizontal() ? facing.toYRot() : 0.0F;   // face away from the dispenser

            if (!VillagerBucketData.releaseMob(source.level(), stack, front, yRot)) {
                return DispenseResult.stoppingFailure();   // spot is blocked, or a zombie villager in Peaceful: just click
            }
            return DispenseBehavior.consumeWithRemainder(source, stack, new ItemStack(Items.BUCKET));
        }

        @Override
        public MapCodec<Release> codec() {
            return MAP_CODEC;
        }
    }
}
