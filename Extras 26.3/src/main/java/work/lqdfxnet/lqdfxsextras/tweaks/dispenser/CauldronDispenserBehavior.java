package work.lqdfxnet.lqdfxsextras.tweaks.dispenser;

import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;

public class CauldronDispenserBehavior {

    private static final DefaultDispenseItemBehavior ITEM_EJECTOR = new DefaultDispenseItemBehavior();

    public static void register() {
        DispenseItemBehavior vanillaBucket      = DispenserBlock.DISPENSER_REGISTRY.get(Items.BUCKET);
        DispenseItemBehavior vanillaWaterBucket = DispenserBlock.DISPENSER_REGISTRY.get(Items.WATER_BUCKET);
        DispenseItemBehavior vanillaLavaBucket  = DispenserBlock.DISPENSER_REGISTRY.get(Items.LAVA_BUCKET);
        DispenseItemBehavior vanillaSnowBucket  = DispenserBlock.DISPENSER_REGISTRY.get(Items.POWDER_SNOW_BUCKET);

        /* -----------------------------------------------------------
         * Empty bucket: pull water, lava, or powder snow out of a cauldron
         * ----------------------------------------------------------- */
        DispenserBlock.registerBehavior(Items.BUCKET, new DefaultDispenseItemBehavior() {
            @Override
            protected @NonNull ItemStack execute(@NonNull BlockSource source, @NonNull ItemStack stack) {
                Level level = source.level();
                BlockPos pos = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
                BlockState state = level.getBlockState(pos);

                if (state.is(Blocks.WATER_CAULDRON)) {
                    level.setBlockAndUpdate(pos, Blocks.CAULDRON.defaultBlockState());
                    level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
                    return exchange(source, stack, new ItemStack(Items.WATER_BUCKET));
                }
                if (state.is(Blocks.LAVA_CAULDRON)) {
                    level.setBlockAndUpdate(pos, Blocks.CAULDRON.defaultBlockState());
                    level.playSound(null, pos, SoundEvents.BUCKET_FILL_LAVA, SoundSource.BLOCKS, 1.0F, 1.0F);
                    return exchange(source, stack, new ItemStack(Items.LAVA_BUCKET));
                }
                if (state.is(Blocks.POWDER_SNOW_CAULDRON)) {
                    level.setBlockAndUpdate(pos, Blocks.CAULDRON.defaultBlockState());
                    level.playSound(null, pos, SoundEvents.BUCKET_FILL_POWDER_SNOW, SoundSource.BLOCKS, 1.0F, 1.0F);
                    return exchange(source, stack, new ItemStack(Items.POWDER_SNOW_BUCKET));
                }
                return vanillaBucket.dispense(source, stack);
            }
        });

        /* -----------------------------------------------------------
         * Water bucket: fill an empty cauldron
         * ----------------------------------------------------------- */
        DispenserBlock.registerBehavior(Items.WATER_BUCKET, new DefaultDispenseItemBehavior() {
            @Override
            protected @NonNull ItemStack execute(@NonNull BlockSource source, @NonNull ItemStack stack) {
                Level level = source.level();
                BlockPos pos = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
                BlockState state = level.getBlockState(pos);

                if (state.is(Blocks.CAULDRON)) {
                    level.setBlockAndUpdate(pos, Blocks.WATER_CAULDRON.defaultBlockState()
                            .setValue(LayeredCauldronBlock.LEVEL, 3));
                    level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                    return exchange(source, stack, new ItemStack(Items.BUCKET));
                }
                return vanillaWaterBucket.dispense(source, stack);
            }
        });

        /* -----------------------------------------------------------
         * Lava bucket: fill an empty cauldron
         * ----------------------------------------------------------- */
        DispenserBlock.registerBehavior(Items.LAVA_BUCKET, new DefaultDispenseItemBehavior() {
            @Override
            protected @NonNull ItemStack execute(@NonNull BlockSource source, @NonNull ItemStack stack) {
                Level level = source.level();
                BlockPos pos = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
                BlockState state = level.getBlockState(pos);

                if (state.is(Blocks.CAULDRON)) {
                    level.setBlockAndUpdate(pos, Blocks.LAVA_CAULDRON.defaultBlockState());
                    level.playSound(null, pos, SoundEvents.BUCKET_EMPTY_LAVA, SoundSource.BLOCKS, 1.0F, 1.0F);
                    return exchange(source, stack, new ItemStack(Items.BUCKET));
                }
                return vanillaLavaBucket.dispense(source, stack);
            }
        });

        /* -----------------------------------------------------------
         * Powder Snow bucket: fill an empty cauldron
         * ----------------------------------------------------------- */
        DispenserBlock.registerBehavior((Items.POWDER_SNOW_BUCKET), new DefaultDispenseItemBehavior() {
            @Override
            protected @NonNull ItemStack execute(@NonNull BlockSource source, @NonNull ItemStack stack) {
                Level level = source.level();
                BlockPos pos = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
                BlockState state = level.getBlockState(pos);

                if (state.is(Blocks.CAULDRON)) {
                    level.setBlockAndUpdate(pos, Blocks.POWDER_SNOW_CAULDRON.defaultBlockState());
                    level.playSound(null, pos, SoundEvents.BUCKET_EMPTY_POWDER_SNOW, SoundSource.BLOCKS, 1.0F, 1.0F);
                    return exchange(source, stack, new ItemStack(Items.BUCKET));
                }
                return vanillaSnowBucket.dispense(source, stack);
            }
        });
    }

    /**
     * Shrinks the dispensed bucket by 1. If that was the last one in the slot,
     * the result item replaces it directly. If there were more buckets left in
     * the slot, the slot can't hold two item types at once, so the result item
     * gets physically ejected the normal way instead, matching vanilla's
     * multi-bucket-stack convention.
     **/
    private static ItemStack exchange(BlockSource source, ItemStack original, ItemStack result) {
        original.shrink(1);
        if (original.isEmpty()) {
            return result;
        }
        ITEM_EJECTOR.dispense(source, result);
        return original;
    }
}