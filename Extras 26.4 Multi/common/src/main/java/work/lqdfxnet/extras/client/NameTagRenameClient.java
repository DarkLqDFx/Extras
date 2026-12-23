package work.lqdfxnet.extras.client;

import net.blay09.mods.balm.platform.event.callback.BlockCallback;
import net.blay09.mods.balm.platform.event.callback.InteractionEventResult;
import net.blay09.mods.balm.platform.event.callback.ItemCallback;
import net.blay09.mods.balm.platform.event.callback.PlayerCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import work.lqdfxnet.extras.menu.custom.NameTagEditScreen;

/**
 * Client side: Shift + Right-Click with a Name Tag opens NameTagEditScreen.
 * The click is canceled on the client, so the server never sees it (nothing else should happen).
 */
public class NameTagRenameClient {

    public static void initialize() {
        // Shift + Right-Click in the air
        ItemCallback.Use.EVENT.register((player, level, hand) -> tryOpenScreen(player, player.getItemInHand(hand)));

        // Shift + Right-Click on a block
        BlockCallback.Use.EVENT.register((player, level, hand, hitResult) -> tryOpenScreen(player, player.getItemInHand(hand)));

        // Shift + Right-Click on a mob, only while the tag has no name yet.
        // A tag that already has a name keeps the normal vanilla behavior (names the mob).
        PlayerCallback.InteractWithEntity.Before.EVENT.register((player, level, hand, entity) -> {
            ItemStack stack = player.getItemInHand(hand);
            return stack.has(DataComponents.CUSTOM_NAME) ? InteractionEventResult.DEFAULT : tryOpenScreen(player, stack);
        });
    }

    private static InteractionEventResult tryOpenScreen(Player player, ItemStack stack) {
        // In single player the server's copy of these events also reaches this class - ignore it
        if (!player.level().isClientSide() || player.isSpectator()) return InteractionEventResult.DEFAULT;
        if (!stack.is(Items.NAME_TAG)) return InteractionEventResult.DEFAULT;
        if (!player.isCrouching()) return InteractionEventResult.DEFAULT;

        Component customName = stack.get(DataComponents.CUSTOM_NAME);
        String current = customName == null ? "" : customName.getString();

        Minecraft.getInstance().gui.setScreen(new NameTagEditScreen(current));
        return InteractionEventResult.SUCCESS;
    }
}
