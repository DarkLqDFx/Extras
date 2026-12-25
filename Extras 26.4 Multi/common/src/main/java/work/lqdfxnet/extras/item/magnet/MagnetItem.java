package work.lqdfxnet.extras.item.magnet;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.extras.menu.custom.MagnetFilterMenu;

import java.util.function.Consumer;

/**
 * Extends the pickup range while it's in the player's inventory or worn as a charm (see MagnetPickup).
 * Right-click turns it on and off. Sneak + right-click opens the filter on tiers that have one.
 */
public class MagnetItem extends Item {

    public final MagnetTier tier;

    public MagnetItem(MagnetTier tier, Properties properties) {
        super(properties);
        this.tier = tier;
    }

    public static boolean isEnabled(ItemStack magnet) {
        return magnet.getOrDefault(MagnetData.ENABLED.get(), true);
    }

    public static MagnetFilter getFilter(ItemStack magnet) {
        return magnet.getOrDefault(MagnetData.FILTER.get(), MagnetFilter.DEFAULT);
    }

    @Override
    public @NonNull InteractionResult use(@NonNull Level level, @NonNull Player player, @NonNull InteractionHand hand) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        ItemStack magnet = player.getItemInHand(hand);
        if (this.tier.hasFilter && player.isSecondaryUseActive()) {
            player.openMenu(new SimpleMenuProvider(
                    (containerId, inventory, menuPlayer) -> new MagnetFilterMenu(containerId, inventory, magnet, hand),
                    magnet.getHoverName()));
            return InteractionResult.SUCCESS;
        }

        boolean enabled = !isEnabled(magnet);
        magnet.set(MagnetData.ENABLED.get(), enabled);
        MagnetToggle.announce(player, magnet, enabled);
        return InteractionResult.SUCCESS;
    }

    // Glints while it's on
    @Override
    public boolean isFoil(@NonNull ItemStack magnet) {
        return isEnabled(magnet);
    }

    @Override
    public void appendHoverText(@NonNull ItemStack magnet, @NonNull TooltipContext context, @NonNull TooltipDisplay display,
                                Consumer<Component> builder, @NonNull TooltipFlag flag) {
        builder.accept(stateName(isEnabled(magnet)));
        builder.accept(Component.translatable("tooltip.lqdfxsextras.magnet.range", this.tier.range).withStyle(ChatFormatting.GRAY));
        builder.accept(Component.translatable(this.tier.pullsExperience
                ? "tooltip.lqdfxsextras.magnet.items_and_xp"
                : "tooltip.lqdfxsextras.magnet.items").withStyle(ChatFormatting.GRAY));
        if (this.tier.hasFilter) {
            MagnetFilter filter = getFilter(magnet);
            long count = filter.toList().stream().filter(stack -> !stack.isEmpty()).count();
            builder.accept(Component.translatable("tooltip.lqdfxsextras.magnet.filter",
                    modeName(filter.whitelist()), count, MagnetFilter.SIZE).withStyle(ChatFormatting.GRAY));
        }
        builder.accept(Component.translatable(this.tier.hasFilter
                ? "tooltip.lqdfxsextras.magnet.hint_filter"
                : "tooltip.lqdfxsextras.magnet.hint", Component.keybind(MagnetToggle.KEY_NAME)).withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
        super.appendHoverText(magnet, context, display, builder, flag);
    }

    public static Component modeName(boolean whitelist) {
        return Component.translatable(whitelist ? "tooltip.lqdfxsextras.magnet.whitelist" : "tooltip.lqdfxsextras.magnet.blacklist");
    }

    public static Component stateName(boolean enabled) {
        return enabled
                ? Component.translatable("tooltip.lqdfxsextras.magnet.on").withStyle(ChatFormatting.GREEN)
                : Component.translatable("tooltip.lqdfxsextras.magnet.off").withStyle(ChatFormatting.RED);
    }
}
