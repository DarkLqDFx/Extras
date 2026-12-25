package work.lqdfxnet.extras.dust;

import net.blay09.mods.balm.core.component.BalmDataComponentTypeRegistrar;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.util.Unit;

import java.util.function.Supplier;

public class DustData {
    public static Supplier<DataComponentType<ToolCoating>> COATING;

    // The next infusion costs half the XP
    public static Supplier<DataComponentType<Unit>> LAPIS_PRIMED;

    public static void initialize(BalmDataComponentTypeRegistrar components) {
        // ignoreSwapAnimation: the uses go down while you mine, and that shouldn't replay the "new item" animation
        COATING = components.<ToolCoating>register("tool_coating", builder -> builder
                .persistent(ToolCoating.CODEC).networkSynchronized(ToolCoating.STREAM_CODEC).ignoreSwapAnimation()).asSupplier();
        LAPIS_PRIMED = components.register("lapis_primed", Unit.CODEC, Unit.STREAM_CODEC).asSupplier();
    }
}
