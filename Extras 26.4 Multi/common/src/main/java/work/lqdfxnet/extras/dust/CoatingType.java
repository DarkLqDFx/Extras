package work.lqdfxnet.extras.dust;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;

import java.util.Locale;

// What a coating does. The effects are in ToolCoating
public enum CoatingType implements StringRepresentable {
    QUARTZ,     // Mines faster
    GOLD,       // More XP from blocks and mobs
    IRON,       // Loses durability half as often
    DIAMOND;    // More melee damage

    public static final Codec<CoatingType> CODEC = StringRepresentable.fromEnum(CoatingType::values);
    public static final StreamCodec<ByteBuf, CoatingType> STREAM_CODEC = ByteBufCodecs.idMapper(i -> values()[i], CoatingType::ordinal);

    public boolean canCoat(ItemStack stack) {
        if (!stack.isDamageableItem()) return false;
        boolean mines = stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.AXES) || stack.is(ItemTags.SHOVELS) || stack.is(ItemTags.HOES);
        boolean melee = stack.has(DataComponents.WEAPON);
        return switch (this) {
            case QUARTZ -> mines;
            case DIAMOND -> melee;
            case GOLD, IRON -> mines || melee || stack.is(ItemTags.BOW_ENCHANTABLE) || stack.is(ItemTags.CROSSBOW_ENCHANTABLE)
                    || stack.is(ItemTags.TRIDENT_ENCHANTABLE);
        };
    }

    @Override
    public @NonNull String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
