package work.lqdfxnet.lqdfxsextras.tweaks.nametags;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import work.lqdfxnet.lqdfxsextras.lqdfxsextras;

/**
 * Server side of the Name Tag rename screen (NameTagEditScreen).
 * The screen sends a RenamePayload; this validates it and sets the custom name on the held Name Tag.
 */
@EventBusSubscriber
public class NameTagRename {

    // Same limit the vanilla anvil uses
    public static final int MAX_NAME_LENGTH = 50;

    /* -----------------------------------------------------------
     * Payload: client -> server
     * ----------------------------------------------------------- */
    public record RenamePayload(String name) implements CustomPacketPayload {

        public static final Type<RenamePayload> TYPE =
                new Type<>(Identifier.fromNamespaceAndPath(lqdfxsextras.MODID, "rename_nametag"));

        public static final StreamCodec<ByteBuf, RenamePayload> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(MAX_NAME_LENGTH), RenamePayload::name,
                RenamePayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(RenamePayload.TYPE, RenamePayload.STREAM_CODEC, NameTagRename::handleRename);
    }

    /* -----------------------------------------------------------
     * Apply the name
     * ----------------------------------------------------------- */
    private static void handleRename(RenamePayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) return;

        // Main hand first, then off hand - same order the client uses to open the screen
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

    /** Strips control characters and the section sign (formatting codes), then trims and length-limits. */
    private static String sanitize(String raw) {
        return raw.strip().codePoints()
                .filter(cp -> cp != '§' && !Character.isISOControl(cp))
                .limit(MAX_NAME_LENGTH)
                .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append)
                .toString()
                .strip();
    }
}