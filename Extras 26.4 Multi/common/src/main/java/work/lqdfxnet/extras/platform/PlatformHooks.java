package work.lqdfxnet.extras.platform;

import net.blay09.mods.balm.Balm;
import net.minecraft.core.Holder;
import net.minecraft.core.component.BlockTransformer;

/** The few things shared code needs that each loader does differently and Balm doesn't cover. */
public interface PlatformHooks {

    PlatformHooks INSTANCE = Balm.<PlatformHooks>platformProxy()
            .withNeoForge("work.lqdfxnet.extras.neoforge.NeoForgePlatformHooks")
            .withFabric("work.lqdfxnet.extras.fabric.FabricPlatformHooks")
            .build();

    /** What a tool turns blocks into, including anything other mods add through the loader. */
    Iterable<BlockTransformer.BlockTransformData> getTransformers(Holder<BlockTransformer> transformer);
}
