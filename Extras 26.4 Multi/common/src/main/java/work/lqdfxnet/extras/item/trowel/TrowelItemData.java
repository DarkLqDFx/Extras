package work.lqdfxnet.extras.item.trowel;

import net.blay09.mods.balm.core.component.BalmDataComponentTypeRegistrar;
import net.minecraft.core.component.DataComponentType;

import java.util.function.Supplier;

public class TrowelItemData {
    public static Supplier<DataComponentType<TrowelItemMode>> MODE;

    public static void initialize(BalmDataComponentTypeRegistrar components) {
        MODE = components.register("iron_trowel_mode", TrowelItemMode.CODEC, TrowelItemMode.STREAM_CODEC).asSupplier();
    }
}
