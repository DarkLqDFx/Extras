package work.lqdfxnet.extras.neoforge;

import net.minecraft.core.Holder;
import net.minecraft.core.component.BlockTransformer;
import net.neoforged.neoforge.common.DataMapHooks;
import work.lqdfxnet.extras.platform.PlatformHooks;

public class NeoForgePlatformHooks implements PlatformHooks {
    @Override
    public Iterable<BlockTransformer.BlockTransformData> getTransformers(Holder<BlockTransformer> transformer) {
        return DataMapHooks.getAllTransformers(transformer);
    }
}
