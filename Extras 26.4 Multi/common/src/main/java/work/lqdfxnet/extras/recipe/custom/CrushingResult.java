package work.lqdfxnet.extras.recipe.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/*
 * One entry in a crushing recipe's "results" list.
 *
 * JSON:
 *   { "id": "lqdfxsextras:iron_dust", "min": 2, "max": 4, "chance": 0.1 }
 *
 *   id      - required
 *   min     - optional, default 1
 *   max     - optional, defaults to min (so "min": 2 alone means exactly 2)
 *   chance  - optional, default 1.0 (always drops). Anything below 1.0 is a bonus roll.
 *   fortune - optional, default "none". "ore_drops" or "uniform_bonus_count" raises the amount like a
 *             Fortune pickaxe would, at the level of the crusher's dimension (see CrushingFortune).
 */
public record CrushingResult(Holder<Item> item, int min, int max, float chance, CrushingFortune fortune) {

    public static final Codec<CrushingResult> CODEC = RecordCodecBuilder.<CrushingResult>create(instance -> instance.group(
            Item.CODEC.fieldOf("id").forGetter(CrushingResult::item),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("min", 1).forGetter(CrushingResult::min),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("max").forGetter(r -> Optional.of(r.max())),
            Codec.floatRange(0f, 1f).optionalFieldOf("chance", 1f).forGetter(CrushingResult::chance),
            CrushingFortune.CODEC.optionalFieldOf("fortune", CrushingFortune.NONE).forGetter(CrushingResult::fortune)
    ).apply(instance, (item, min, max, chance, fortune) ->
            new CrushingResult(item, min, max.orElse(min), chance, fortune)))
            .validate(r -> r.min() <= r.max()
                    ? DataResult.success(r)
                    : DataResult.error(() -> "Crushing result " + r.item().getRegisteredName()
                            + " has min (" + r.min() + ") greater than max (" + r.max() + ")"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CrushingResult> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.holderRegistry(Registries.ITEM), CrushingResult::item,
            ByteBufCodecs.VAR_INT, CrushingResult::min,
            ByteBufCodecs.VAR_INT, CrushingResult::max,
            ByteBufCodecs.FLOAT, CrushingResult::chance,
            CrushingFortune.STREAM_CODEC, CrushingResult::fortune,
            CrushingResult::new);

    // Rolls this entry. Returns ItemStack.EMPTY if a bonus chance fails.
    public ItemStack roll(RandomSource random, int fortuneLevel) {
        if (chance < 1f && random.nextFloat() >= chance) {
            return ItemStack.EMPTY;
        }
        int count = (min == max) ? min : random.nextIntBetweenInclusive(min, max);
        return new ItemStack(item, fortune.apply(random, count, fortuneLevel));
    }

    // The most this entry can ever produce - used to check output space before crushing.
    public ItemStack worstCase(int fortuneLevel) {
        return new ItemStack(item, maxCount(fortuneLevel));
    }

    public int maxCount(int fortuneLevel) {
        return fortune.max(max, fortuneLevel);
    }
}
