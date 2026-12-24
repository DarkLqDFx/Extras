package work.lqdfxnet.extras.recipe.custom;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.extras.recipe.ModCustomRecipes;

import java.util.ArrayList;
import java.util.List;

/**
 * JSON:
 * {
 *   "type": "lqdfxsextras:stone_crushing",
 *   "ingredient": "minecraft:iron_ore",
 *   "processing_time": 200,          (optional, default 200)
 *   "results": [
 *     { "id": "minecraft:gravel" },
 *     { "id": "minecraft:raw_iron", "fortune": "ore_drops" },
 *     { "id": "minecraft:flint", "chance": 0.1 }
 *   ]
 * }
 */
public record StoneCrushingRecipe(Ingredient ingredient, int processingTime, List<CrushingResult> results)
        implements Recipe<StoneCrushingRecipeInput> {

    public static final int DEFAULT_PROCESSING_TIME = 200;

    public static final MapCodec<StoneCrushingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Ingredient.CODEC.fieldOf("ingredient").forGetter(StoneCrushingRecipe::ingredient),
                    ExtraCodecs.POSITIVE_INT.optionalFieldOf("processing_time", DEFAULT_PROCESSING_TIME)
                            .forGetter(StoneCrushingRecipe::processingTime),
                    ExtraCodecs.nonEmptyList(CrushingResult.CODEC.listOf()).fieldOf("results")
                            .forGetter(StoneCrushingRecipe::results)
            ).apply(instance, StoneCrushingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, StoneCrushingRecipe> STREAM_CODEC =
            StreamCodec.composite(
                    Ingredient.CONTENTS_STREAM_CODEC, StoneCrushingRecipe::ingredient,
                    ByteBufCodecs.VAR_INT, StoneCrushingRecipe::processingTime,
                    CrushingResult.STREAM_CODEC.apply(ByteBufCodecs.list()), StoneCrushingRecipe::results,
                    StoneCrushingRecipe::new
            );

    // Rolls every result entry. Failed bonus rolls are left out.
    public List<ItemStack> rollResults(RandomSource random, int fortuneLevel) {
        List<ItemStack> rolled = new ArrayList<>();
        for (CrushingResult result : results) {
            ItemStack stack = result.roll(random, fortuneLevel);
            if (!stack.isEmpty()) {
                rolled.add(stack);
            }
        }
        return rolled;
    }

    // Every entry at its max count, bonuses and Fortune included - the most one crush can ever output.
    public List<ItemStack> worstCaseResults(int fortuneLevel) {
        List<ItemStack> list = new ArrayList<>();
        for (CrushingResult result : results) {
            list.add(result.worstCase(fortuneLevel));
        }
        return list;
    }

    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        list.add(ingredient);
        return list;
    }

    @Override
    public boolean matches(@NonNull StoneCrushingRecipeInput input, Level level) {
        if (level.isClientSide()) return false;

        return ingredient.test(input.getItem(0));
    }

    // Vanilla wants a single result here. The crusher itself uses rollResults() instead;
    // this just returns the first guaranteed result so anything that asks gets something sensible.
    @Override
    public @NonNull ItemStack assemble(@NonNull StoneCrushingRecipeInput input) {
        for (CrushingResult result : results) {
            if (result.chance() >= 1f) {
                return new ItemStack(result.item(), result.min());
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public @NonNull String group() {
        return "Stone Crushing";
    }

    @Override
    public @NonNull RecipeSerializer<? extends Recipe<StoneCrushingRecipeInput>> getSerializer() {
        return ModCustomRecipes.STONE_CRUSHING_SERIALIZER.get();
    }

    @Override
    public @NonNull RecipeType<? extends Recipe<StoneCrushingRecipeInput>> getType() {
        return ModCustomRecipes.STONE_CRUSHING_TYPE.get();
    }

    @Override
    public @NonNull PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public @NonNull RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }

    @Override
    public boolean isSpecial() {
        return true;   // not a recipe-book recipe: only used by the Sawmill's own screen
    }
}
