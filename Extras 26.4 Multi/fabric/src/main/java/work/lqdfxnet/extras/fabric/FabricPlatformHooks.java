package work.lqdfxnet.extras.fabric;

import net.minecraft.core.Holder;
import net.minecraft.core.component.BlockTransformer;
import work.lqdfxnet.extras.platform.PlatformHooks;

public class FabricPlatformHooks implements PlatformHooks {
    @Override
    public Iterable<BlockTransformer.BlockTransformData> getTransformers(Holder<BlockTransformer> transformer) {
        return transformer.value().transforms();
    }
}
