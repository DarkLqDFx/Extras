package work.lqdfxnet.extras.tweaks.dispenser;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.dispenser.DropItemDispenseBehavior;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;

/**
 * <p>Dispensers fill and empty cauldrons. Returning failure() passes the item on to the next entry in the
 * dispense_behavior list (the vanilla bucket behavior).</p>
 */
public class CauldronDispenserBehavior {

    /** Empty bucket: pull water, lava, or powder snow out of a cauldron. */
    public static class Drain implements DispenseBehavior {
        public static final MapCodec<Drain> MAP_CODEC = MapCodec.unit(new Drain());

        @Override
        public DispenseResult execute(BlockSource source, @NonNull ItemStack stack) {
            BlockState state = source.level().getBlockState(front(source));

            if (state.is(Blocks.WATER_CAULDRON)) {
                return swap(source, stack, Blocks.CAULDRON.defaultBlockState(), SoundEvents.BUCKET_FILL, Items.WATER_BUCKET);
            }
            if (state.is(Blocks.LAVA_CAULDRON)) {
                return swap(source, stack, Blocks.CAULDRON.defaultBlockState(), SoundEvents.BUCKET_FILL_LAVA, Items.LAVA_BUCKET);
            }
            if (state.is(Blocks.POWDER_SNOW_CAULDRON)) {
                return swap(source, stack, Blocks.CAULDRON.defaultBlockState(), SoundEvents.BUCKET_FILL_POWDER_SNOW, Items.POWDER_SNOW_BUCKET);
            }
            return DispenseResult.failure();
        }

        @Override
        public MapCodec<Drain> codec() {
            return MAP_CODEC;
        }
    }

    /** Water, lava and powder snow buckets: fill an empty cauldron. */
    public static class Fill implements DispenseBehavior {
        public static final MapCodec<Fill> MAP_CODEC = MapCodec.unit(new Fill());

        @Override
        public DispenseResult execute(BlockSource source, @NonNull ItemStack stack) {
            if (!source.level().getBlockState(front(source)).is(Blocks.CAULDRON)) {
                return DispenseResult.failure();
            }

            if (stack.is(Items.WATER_BUCKET)) {
                return swap(source, stack, Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3),
                        SoundEvents.BUCKET_EMPTY, Items.BUCKET);
            }
            if (stack.is(Items.LAVA_BUCKET)) {
                return swap(source, stack, Blocks.LAVA_CAULDRON.defaultBlockState(), SoundEvents.BUCKET_EMPTY_LAVA, Items.BUCKET);
            }
            if (stack.is(Items.POWDER_SNOW_BUCKET)) {
                return swap(source, stack, Blocks.POWDER_SNOW_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3), SoundEvents.BUCKET_EMPTY_POWDER_SNOW.value(), Items.BUCKET);
            }
            return DispenseResult.failure();
        }

        @Override
        public MapCodec<Fill> codec() {
            return MAP_CODEC;
        }
    }

    private static BlockPos front(BlockSource source) {
        return source.pos().relative(source.state().getValue(DispenserBlock.FACING));
    }

    /**
     * Changes the cauldron and shrinks the dispensed bucket by 1. If that was the last one in the slot,
     * the result item replaces it directly, otherwise the result item gets ejected.
     **/
    private static DispenseBehavior.DispenseResult swap(BlockSource source, ItemStack original, BlockState newState,
                                                        SoundEvent sound, Item resultItem) {
        Level level = source.level();
        BlockPos pos = front(source);
        level.setBlockAndUpdate(pos, newState);
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);

        ItemStack result = new ItemStack(resultItem);
        original.shrink(1);
        if (original.isEmpty()) {
            return DispenseBehavior.DispenseResult.success(result);
        }
        DropItemDispenseBehavior.spawnItem(source, result);
        return DispenseBehavior.DispenseResult.success(original);
    }
}
