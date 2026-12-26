package work.lqdfxnet.extras.item.sledgehammer;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.extras.item.areatool.AreaTool;
import work.lqdfxnet.extras.item.areatool.AreaToolMaterials;

import java.util.function.Consumer;

/** A pickaxe that mines a 3x3 area (see AreaMining). */
public class SledgeHammerItem extends Item implements AreaTool {

    public SledgeHammerItem(Properties properties) {
        super(properties);
    }

    public static Properties stats(Properties properties, ToolMaterial material) {
        return properties.pickaxe(material, AreaToolMaterials.ATTACK_DAMAGE, AreaToolMaterials.ATTACK_SPEED);
    }

    @Override
    public void appendHoverText(@NonNull ItemStack stack, @NonNull TooltipContext context, @NonNull TooltipDisplay display,
                                Consumer<Component> builder, @NonNull TooltipFlag flag) {
        builder.accept(Component.translatable("tooltip.lqdfxsextras.area_tool").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, display, builder, flag);
    }
}
