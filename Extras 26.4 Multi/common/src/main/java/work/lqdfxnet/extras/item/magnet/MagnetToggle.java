package work.lqdfxnet.extras.item.magnet;

import net.blay09.mods.balm.Balm;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.extras.Lqdfxsextras;
import work.lqdfxnet.extras.platform.PlatformHooks;
import work.lqdfxnet.extras.platform.WornItem;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Turns magnets on and off, by right-click (MagnetItem) or with the hotkey (MagnetKey on the client).
 * The hotkey reaches every magnet the player carries or wears: if any is on they all go off,
 * otherwise the highest tier goes on.
 */
public class MagnetToggle {

    // The hotkey itself is registered in MagnetKey on the client
    public static final String KEY_NAME = "key.lqdfxsextras.toggle_magnet";

    /** Client -> server: the hotkey was pressed. */
    public record TogglePayload() implements CustomPacketPayload {
        public static final Type<TogglePayload> TYPE = new Type<>(Lqdfxsextras.id("toggle_magnet"));
        public static final StreamCodec<RegistryFriendlyByteBuf, TogglePayload> STREAM_CODEC = StreamCodec.unit(new TogglePayload());

        @Override
        public @NonNull Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    // A magnet, and how to put a changed copy of it back
    private record Carried(ItemStack magnet, Consumer<ItemStack> setter) {}

    public static void initialize() {
        Balm.networking().registerServerboundPacket(TogglePayload.TYPE, TogglePayload.class, TogglePayload.STREAM_CODEC,
                (player, payload) -> toggleCarried(player));
    }

    private static void toggleCarried(ServerPlayer player) {
        if (player.isSpectator() || !player.isAlive()) return;

        List<Carried> magnets = findMagnets(player);
        if (magnets.isEmpty()) {
            player.sendOverlayMessage(Component.translatable("message.lqdfxsextras.magnet.none"));
            return;
        }

        List<Carried> enabled = magnets.stream().filter(carried -> MagnetItem.isEnabled(carried.magnet())).toList();
        if (enabled.isEmpty()) {
            Carried best = strongest(magnets);
            set(best, true);
            announce(player, best.magnet(), true);
        } else {
            enabled.forEach(carried -> set(carried, false));
            announce(player, strongest(enabled).magnet(), false);
        }
    }

    private static List<Carried> findMagnets(ServerPlayer player) {
        List<Carried> magnets = new ArrayList<>();
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            int slot = i;
            ItemStack stack = inventory.getItem(slot);
            if (stack.getItem() instanceof MagnetItem) magnets.add(new Carried(stack, changed -> inventory.setItem(slot, changed)));
        }
        for (WornItem worn : PlatformHooks.INSTANCE.getWornAccessories(player)) {
            if (worn.stack().getItem() instanceof MagnetItem) magnets.add(new Carried(worn.stack(), worn.setter()));
        }
        return magnets;
    }

    private static Carried strongest(List<Carried> magnets) {
        Carried best = magnets.getFirst();
        for (Carried carried : magnets) {
            if (tier(carried).compareTo(tier(best)) > 0) best = carried;
        }
        return best;
    }

    private static MagnetTier tier(Carried carried) {
        return ((MagnetItem) carried.magnet().getItem()).tier;
    }

    private static void set(Carried carried, boolean enabled) {
        ItemStack changed = carried.magnet().copy();
        changed.set(MagnetData.ENABLED.get(), enabled);
        carried.setter().accept(changed);
    }

    /** The message above the hotbar and the click sound. */
    public static void announce(Player player, ItemStack magnet, boolean enabled) {
        player.sendOverlayMessage(Component.translatable("message.lqdfxsextras.magnet", magnet.getHoverName(), MagnetItem.stateName(enabled)));
        player.level().playSound(null, player.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.5F, enabled ? 1.2F : 0.8F);
    }
}
