package work.lqdfxnet.extras.item.excavator;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.extras.Config;
import work.lqdfxnet.extras.item.areatool.AreaTool;
import work.lqdfxnet.extras.item.areatool.AreaToolMaterials;

import java.util.function.Consumer;

/** A shovel that mines a 3x3 area (see AreaMining). It only makes paths if the config option is on, also 3x3. */
public class ExcavatorItem extends Item implements AreaTool {

    public ExcavatorItem(Properties properties) {
        super(properties);
    }

    public static Properties stats(Properties properties, ToolMaterial material) {
        return properties.shovel(material, AreaToolMaterials.ATTACK_DAMAGE, AreaToolMaterials.ATTACK_SPEED);
    }

    // The normal shovel use, on the clicked block first and then on the blocks around it. Sneak for a single block
    @Override
    public @NonNull InteractionResult useOn(@NonNull UseOnContext context) {
        if (!Config.excavatorPaths.get()) return InteractionResult.PASS;

        InteractionResult result = super.useOn(context);
        Player player = context.getPlayer();
        if (!result.consumesAction() || player == null || player.isShiftKeyDown() || !(context.getLevel() instanceof ServerLevel level)) return result;

        BlockPos center = context.getClickedPos();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-1, 0, -1), center.offset(1, 0, 1))) {
            ItemStack tool = context.getItemInHand();
            if (tool.isEmpty()) break;
            if (pos.equals(center) || !level.mayInteract(player, pos) || !player.mayUseItemAt(pos, context.getClickedFace(), tool)) continue;
            super.useOn(new UseOnContext(player, context.getHand(),
                    new BlockHitResult(Vec3.atCenterOf(pos), context.getClickedFace(), pos.immutable(), false)));
        }
        return result;
    }

    @Override
    public void appendHoverText(@NonNull ItemStack stack, @NonNull TooltipContext context, @NonNull TooltipDisplay display,
                                Consumer<Component> builder, @NonNull TooltipFlag flag) {
        builder.accept(Component.translatable("tooltip.lqdfxsextras.area_tool").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, display, builder, flag);
    }
}
