package work.lqdfxnet.extras.client;

import net.blay09.mods.balm.platform.event.callback.ItemCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import work.lqdfxnet.extras.Config;
import work.lqdfxnet.extras.dust.DustData;
import work.lqdfxnet.extras.dust.DustType;
import work.lqdfxnet.extras.dust.ToolCoating;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Tooltip lines: what a dust can do, and the coating or lapis priming on an item. */
public class DustTooltips {

    public static void initialize() {
        ItemCallback.Tooltip.EVENT.register(DustTooltips::addLines);
    }

    public static void addLines(ItemStack stack, List<Component> tooltip, TooltipFlag flag) {
        List<Component> lines = new ArrayList<>();

        DustType dust = DustType.of(stack);
        if (dust != null) {
            String name = dust.name().toLowerCase(Locale.ROOT);
            if (Config.dustInfusing.get()) {
                lines.add(Component.translatable("tooltip.lqdfxsextras.dust.infuse." + name).withStyle(ChatFormatting.GRAY));
            }
            if (dust.hasRepairs() && Config.dustRepairs.get()) {
                lines.add(Component.translatable("tooltip.lqdfxsextras.dust.repair").withStyle(ChatFormatting.GRAY));
            }
            if (dust.coating != null && Config.toolCoatings.get()) {
                Component effect = Component.translatable("tooltip.lqdfxsextras.coating." + dust.coating.getSerializedName() + ".effect");
                lines.add(Component.translatable("tooltip.lqdfxsextras.dust.coat", effect).withStyle(ChatFormatting.GRAY));
            }
        }

        ToolCoating coating = ToolCoating.get(stack);
        if (coating != null) {
            String key = "tooltip.lqdfxsextras.coating." + coating.type().getSerializedName();
            lines.add(Component.translatable("tooltip.lqdfxsextras.coating", Component.translatable(key),
                    Component.translatable(key + ".effect"), coating.uses()).withStyle(ChatFormatting.AQUA));
        }
        if (stack.has(DustData.LAPIS_PRIMED.get())) {
            lines.add(Component.translatable("tooltip.lqdfxsextras.lapis_primed").withStyle(ChatFormatting.BLUE));
        }

        // Right under the item's name
        tooltip.addAll(Math.min(1, tooltip.size()), lines);
    }
}
