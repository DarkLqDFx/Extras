package work.lqdfxnet.lqdfxsextras.item.trowel;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import org.jspecify.annotations.NonNull;

import java.util.Locale;

// How the trowel picks which hotbar block to place. Stored per-trowel in a data component.
public enum TrowelItemMode implements StringRepresentable {
    RANDOM,         // Every block equally likely
    HOTBAR_ORDER,   // Left-most block in hotbar is most likely, right-most least likely
    STACK_SIZE,     // Bigger stacks are picked more often
    BOTH;           // Hotbar order and stack size multiplied together

    public static final Codec<TrowelItemMode> CODEC = StringRepresentable.fromEnum(TrowelItemMode::values);
    public static final StreamCodec<ByteBuf, TrowelItemMode> STREAM_CODEC =
            ByteBufCodecs.idMapper(i -> values()[i], TrowelItemMode::ordinal);

    public TrowelItemMode next() {
        return values()[(ordinal() + 1) % values().length];
    }

    public Component displayName() {
        return Component.translatable("item.lqdfxsextras.iron_trowel.mode." + getSerializedName());
    }

    @Override
    public @NonNull String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
