package work.lqdfxnet.lqdfxsextras.item.buckets;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.lqdfxsextras.item.ModItems;

/**
 * Dispensers can bucket and release villagers.
 * Must be registered AFTER CauldronDispenserBehavior, because the empty-bucket behavior here
 * falls back to whatever #Items.BUCKET did before (cauldrons, then vanilla fluid pickup).
 */
public class VillagerBucketDispenserBehavior {

    public static void register() {

        /* -----------------------------------------------------------
         * Empty bucket: scoop up a villager standing in front of the dispenser
         * ----------------------------------------------------------- */
        DispenseItemBehavior previousBucket = DispenserBlock.DISPENSER_REGISTRY.get(Items.BUCKET);

        DispenserBlock.registerBehavior(Items.BUCKET, new DefaultDispenseItemBehavior() {
            @Override
            protected @NonNull ItemStack execute(@NonNull BlockSource source, @NonNull ItemStack stack) {
                ServerLevel level = source.level();
                BlockPos front = source.pos().relative(source.state().getValue(DispenserBlock.FACING));

                for (Villager villager : level.getEntitiesOfClass(Villager.class, new AABB(front))) {
                    ItemStack filled = VillagerBucketData.bucketVillager(villager);
                    if (filled != null) {
                        level.playSound(null, front, SoundEvents.VILLAGER_NO, SoundSource.BLOCKS, 1.0F, 1.0F);
                        // Removes one empty bucket; the filled one goes into the dispenser (or pops out if full)
                        return consumeWithRemainder(source, stack, filled);
                    }
                }
                return previousBucket.dispense(source, stack);   // no villager: cauldron / fluid behavior
            }
        });

        /* -----------------------------------------------------------
         * Villager bucket: release the villager in front of the dispenser
         * ----------------------------------------------------------- */
        DispenseItemBehavior release = new OptionalDispenseItemBehavior() {
            @Override
            protected @NonNull ItemStack execute(BlockSource source, @NonNull ItemStack stack) {
                Direction facing = source.state().getValue(DispenserBlock.FACING);
                BlockPos front = source.pos().relative(facing);
                float yRot = facing.getAxis().isHorizontal() ? facing.toYRot() : 0.0F;   // face away from the dispenser

                boolean released = VillagerBucketData.releaseVillager(source.level(), stack, front, yRot);
                setSuccess(released);                                   // fail click if the spot is blocked
                return released ? consumeWithRemainder(source, stack, new ItemStack(Items.BUCKET)) : stack;
            }
        };
        ModItems.VILLAGER_BUCKET_BY_TYPE.values()
                .forEach(item -> DispenserBlock.registerBehavior(item.get(), release));
    }
}
