package work.lqdfxnet.extras.item.magnet;

import com.mojang.serialization.Codec;
import net.blay09.mods.balm.core.component.BalmDataComponentTypeRegistrar;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;

import java.util.function.Supplier;

public class MagnetData {
    // Missing = on, so a freshly crafted magnet works right away
    public static Supplier<DataComponentType<Boolean>> ENABLED;
    public static Supplier<DataComponentType<MagnetFilter>> FILTER;

    public static void initialize(BalmDataComponentTypeRegistrar components) {
        ENABLED = components.register("magnet_enabled", Codec.BOOL, ByteBufCodecs.BOOL).asSupplier();
        FILTER = components.register("magnet_filter", MagnetFilter.CODEC, MagnetFilter.STREAM_CODEC).asSupplier();
    }
}
