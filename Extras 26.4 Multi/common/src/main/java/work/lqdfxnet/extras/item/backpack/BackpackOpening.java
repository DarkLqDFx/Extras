package work.lqdfxnet.extras.item.backpack;

import net.blay09.mods.balm.Balm;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.extras.Lqdfxsextras;

/** Opens a backpack with the hotkey: the worn one, or the one under the mouse in an inventory screen. */
public class BackpackOpening {

    // The hotkey itself is registered in BackpackKey on the client
    public static final String KEY_NAME = "key.lqdfxsextras.open_backpack";

    /** Stands for "whatever backpack I'm wearing" instead of a slot number. */
    public static final int WORN = -1;

    /** Client -> server: the hotkey was pressed. The slot is one of the player's own inventory slots, or {@link #WORN}. */
    public record OpenPayload(int inventorySlot) implements CustomPacketPayload {
        public static final Type<OpenPayload> TYPE = new Type<>(Lqdfxsextras.id("open_backpack"));
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenPayload> STREAM_CODEC =
                StreamCodec.composite(ByteBufCodecs.VAR_INT, OpenPayload::inventorySlot, OpenPayload::new);

        @Override
        public @NonNull Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public static void initialize() {
        Balm.networking().registerServerboundPacket(OpenPayload.TYPE, OpenPayload.class, OpenPayload.STREAM_CODEC,
                (player, payload) -> open(player, payload.inventorySlot()));
    }

    public static void open(ServerPlayer player, int requestedSlot) {
        if (player.isSpectator() || !player.isAlive()) return;

        // The back slot from Curios or Trinkets goes before the chest slot
        if (requestedSlot == WORN && !BackpackItem.getWornInBackSlot(player).isEmpty()) {
            player.doCloseContainer(); // see below
            BackpackItem.openFromBackSlot(player);
            return;
        }

        Inventory inventory = player.getInventory();
        int slot = requestedSlot == WORN ? EquipmentSlot.CHEST.getIndex(Inventory.INVENTORY_SIZE) : requestedSlot;
        if (slot < 0 || slot >= inventory.getContainerSize()) return;

        if (!(inventory.getItem(slot).getItem() instanceof BackpackItem)) {
            if (requestedSlot == WORN) player.sendOverlayMessage(Component.translatable("message.lqdfxsextras.backpack.none"));
            return;
        }

        // Closes the screen it was opened from first, so items on the cursor or in the 2x2 crafting grid go back to the player
        player.doCloseContainer();
        BackpackItem.open(player, slot);
    }
}
