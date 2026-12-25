package work.lqdfxnet.extras.recipe.custom;

import com.mojang.serialization.Codec;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.extras.Config;

/**
 * How a crushing result reacts to the Fortune level the Stone Crusher works at. The level depends on the
 * dimension the crusher stands in and the higherOreRates config option, see {@link #levelIn}. Same formulas (and names) as vanilla's "apply_bonus"
 * loot function, so an ore gives what a Fortune pickaxe of that level would.
 */
public enum CrushingFortune implements StringRepresentable {
    /** Always just the base amount. */
    NONE("none"),
    /** Most ores: base amount x1, or x2 up to x(level + 1). */
    ORE_DROPS("ore_drops"),
    /** Redstone ore: base amount plus 0 to level extra. */
    UNIFORM_BONUS_COUNT("uniform_bonus_count");

    public static final Codec<CrushingFortune> CODEC = StringRepresentable.fromEnum(CrushingFortune::values);
    public static final StreamCodec<FriendlyByteBuf, CrushingFortune> STREAM_CODEC = StreamCodec.of(
            FriendlyByteBuf::writeEnum, buffer -> buffer.readEnum(CrushingFortune.class));

    private final String name;

    CrushingFortune(String name) {
        this.name = name;
    }

    /** Fortune level everywhere except the Nether (Overworld, End, modded dimensions). */
    public static int defaultLevel() {
        return Config.crusherHigherOreRates.get() ? 3 : 1;
    }

    public static int netherLevel() {
        return Config.crusherHigherOreRates.get() ? 4 : 2;
    }

    /** The Fortune level a Stone Crusher works at in this dimension. */
    public static int levelIn(ResourceKey<Level> dimension) {
        return dimension == Level.NETHER ? netherLevel() : defaultLevel();
    }

    public int apply(RandomSource random, int count, int level) {
        return switch (this) {
            case NONE -> count;
            // One roll in (level + 2) is a 0 and another a 1, and both leave the amount as it is
            case ORE_DROPS -> count * Math.max(1, random.nextInt(level + 2));
            case UNIFORM_BONUS_COUNT -> count + random.nextInt(level + 1);
        };
    }

    /** The most {@link #apply} can return. */
    public int max(int count, int level) {
        return switch (this) {
            case NONE -> count;
            case ORE_DROPS -> count * (level + 1);
            case UNIFORM_BONUS_COUNT -> count + level;
        };
    }

    @Override
    public @NonNull String getSerializedName() {
        return name;
    }
}
