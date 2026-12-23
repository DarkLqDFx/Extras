package work.lqdfxnet.lqdfxsextras.item.trowel;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;
import work.lqdfxnet.lqdfxsextras.lqdfxsextras;

import java.util.function.Supplier;

public class TrowelItemData {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, lqdfxsextras.MODID);

    public static final Supplier<DataComponentType<TrowelItemMode>> MODE =
            DATA_COMPONENTS.registerComponentType("iron_trowel_mode", builder -> builder
                    .persistent(TrowelItemMode.CODEC)
                    .networkSynchronized(TrowelItemMode.STREAM_CODEC));
}
