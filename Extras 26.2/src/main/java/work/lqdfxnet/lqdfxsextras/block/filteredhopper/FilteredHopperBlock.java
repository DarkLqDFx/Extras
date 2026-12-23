package work.lqdfxnet.lqdfxsextras.block.filteredhopper;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public class FilteredHopperBlock extends BaseEntityBlock {
    public FilteredHopperBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<FilteredHopperBlock> codec() {
        return CODEC;
    }

    public static final MapCodec<FilteredHopperBlock> CODEC = simpleCodec(FilteredHopperBlock::new);

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return null;
    }
}
