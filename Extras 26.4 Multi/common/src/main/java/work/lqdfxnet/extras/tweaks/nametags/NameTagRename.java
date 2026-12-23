package work.lqdfxnet.extras.tweaks.nametags;

import net.blay09.mods.balm.Balm;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.extras.Lqdfxsextras;

/**
 * Server side of the Name Tag rename screen (NameTagEditScreen).
 * The screen sends a RenamePayload; this validates it and sets the custom name on the held Name Tag.
 */
public class NameTagRename {

    // Same limit the vanilla anvil uses
    public static final int MAX_NAME_LENGTH = 50;

    /* -----------------------------------------------------------
     * Payload: client -> server
     * ----------------------------------------------------------- */
    public record RenamePayload(String name) implements CustomPacketPayload {

        public static final Type<RenamePayload> TYPE =
                new Type<>(Lqdfxsextras.id("rename_nametag"));

        public static final StreamCodec<RegistryFriendlyByteBuf, RenamePayload> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(MAX_NAME_LENGTH), RenamePayload::name,
                RenamePayload::new);

        @Override
        public @NonNull Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public static void initialize() {
        Balm.networking().registerServerboundPacket(RenamePayload.TYPE, RenamePayload.class, RenamePayload.STREAM_CODEC, NameTagRename::handleRename);
    }

    // Apply the name
    private static void handleRename(ServerPlayer player, RenamePayload payload) {
        // Main hand first, then offhand - same order the client uses to open the screen
        ItemStack tag = player.getMainHandItem();
        if (!tag.is(Items.NAME_TAG)) tag = player.getOffhandItem();
        if (!tag.is(Items.NAME_TAG)) {
            player.sendSystemMessage(Component.translatable("message.lqdfxsextras.nametag_need_tag"), true);
            return;
        }

        String name = sanitize(payload.name());

        if (name.isEmpty()) {
            tag.remove(DataComponents.CUSTOM_NAME);
            player.sendSystemMessage(Component.translatable("message.lqdfxsextras.nametag_cleared"), true);
        } else {
            tag.set(DataComponents.CUSTOM_NAME, Component.literal(name));
            player.sendSystemMessage(Component.translatable("message.lqdfxsextras.nametag_renamed", name), true);
        }
    }

    // Strips control characters and the section sign (formatting codes), then trims and length-limits.
    private static String sanitize(String raw) {
        return raw.strip().codePoints()
                .filter(cp -> cp != '§' && !Character.isISOControl(cp))
                .limit(MAX_NAME_LENGTH)
                .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append)
                .toString()
                .strip();
    }
}
