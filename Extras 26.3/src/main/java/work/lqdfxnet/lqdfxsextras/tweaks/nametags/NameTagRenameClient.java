package work.lqdfxnet.lqdfxsextras.tweaks.nametags;

import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import work.lqdfxnet.lqdfxsextras.menu.custom.NameTagEditScreen;

/**
 * Client side: Shift + Right-Click with a Name Tag opens NameTagEditScreen.
 * The click is canceled on the client, so the server never sees it (nothing else should happen).
 */
@EventBusSubscriber(value = Dist.CLIENT)
public class NameTagRenameClient {

    // Shift + Right-Click in the air
    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (tryOpenScreen(event.getEntity(), event.getItemStack())) {
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    // Shift + Right-Click on a block
    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (tryOpenScreen(event.getEntity(), event.getItemStack())) {
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    // Shift + Right-Click on a mob, only while the tag has no name yet.
    // A tag that already has a name keeps the normal vanilla behavior (names the mob).
    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getItemStack().has(DataComponents.CUSTOM_NAME)) return;

        if (tryOpenScreen(event.getEntity(), event.getItemStack())) {
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    private static boolean tryOpenScreen(Player player, ItemStack stack) {
        // In single player the server's copy of these events also reaches this class - ignore it
        if (!player.level().isClientSide()) return false;
        if (!stack.is(Items.NAME_TAG)) return false;
        if (!player.isCrouching()) return false;

        Component customName = stack.get(DataComponents.CUSTOM_NAME);
        String current = customName == null ? "" : customName.getString();

        Minecraft.getInstance().gui.setScreen(new NameTagEditScreen(current));
        return true;
    }
}