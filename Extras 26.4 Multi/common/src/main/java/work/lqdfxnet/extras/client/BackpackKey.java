package work.lqdfxnet.extras.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.client.BalmClientRegistrars;
import net.blay09.mods.balm.client.platform.event.callback.ClientTickCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import work.lqdfxnet.extras.item.backpack.BackpackItem;
import work.lqdfxnet.extras.item.backpack.BackpackOpening;
import work.lqdfxnet.extras.menu.custom.BackpackMenu;

/**
 * The key that opens a backpack, B unless the player changes it in the vanilla Controls screen. While playing it opens
 * the worn backpack. In an inventory screen it opens the one under the mouse, and it closes a backpack that's open.
 */
public class BackpackKey {

    private static final int NOT_FOUND = -2; // BackpackOpening.WORN is -1

    private static KeyMapping openBackpack;

    public static void initialize(BalmClientRegistrars registrars) {
        registrars.keyMappings(keys -> openBackpack = keys.register(BackpackOpening.KEY_NAME, InputConstants.KEY_B, ModKeys.CATEGORY));

        ClientTickCallback.AFTER.register(client -> {
            while (openBackpack.consumeClick()) {
                if (client.player != null) send(BackpackOpening.WORN);
            }
        });
    }

    /**
     * Key presses in inventory screens, from AbstractContainerScreenMixin.
     *
     * @return true when the key did something here, so the screen should ignore it
     */
    public static boolean pressedInScreen(AbstractContainerScreen<?> screen, @Nullable Slot hovered, Inventory inventory, KeyEvent event) {
        if (!openBackpack.matches(event)) return false;

        int slot = findBackpack(hovered, inventory);
        boolean alreadyOpen = screen.getMenu() instanceof BackpackMenu menu && (slot == NOT_FOUND || menu.isLocked(slot));
        if (slot == NOT_FOUND && !alreadyOpen) return false;

        // Holding the key down would keep opening and closing it
        if (!event.repeat()) {
            if (alreadyOpen) screen.onClose();
            else send(slot);
        }
        return true;
    }

    // Looks the stack up in the inventory, because the creative screen numbers its slots differently
    private static int findBackpack(@Nullable Slot hovered, Inventory inventory) {
        if (hovered == null) return NOT_FOUND;
        ItemStack stack = hovered.getItem();
        if (!(stack.getItem() instanceof BackpackItem)) return NOT_FOUND;
        if (isInBackSlot(hovered, stack, inventory.player)) return BackpackOpening.WORN;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (inventory.getItem(slot) == stack) return slot;
        }
        return NOT_FOUND;
    }

    // Curios slots hand out copies and have a stand-in container without slots, so those can only be compared by contents
    private static boolean isInBackSlot(Slot hovered, ItemStack stack, Player player) {
        ItemStack worn = BackpackItem.getWornInBackSlot(player);
        return stack == worn || hovered.container.getContainerSize() == 0 && ItemStack.matches(stack, worn);
    }

    private static void send(int slot) {
        Balm.networking().sendToServer(new BackpackOpening.OpenPayload(slot));
    }
}
