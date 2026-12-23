package work.lqdfxnet.lqdfxsextras.recipe.custom;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.lqdfxsextras.recipe.ModCustomRecipes;

/*
 * Sawmill recipe: one input item -> one result stack. The wood equivalent of vanilla's stonecutting recipe.
 *
 * JSON:
 * {
 *   "type": "lqdfxsextras:sawing",
 *   "ingredient": "minecraft:oak_planks",
 *   "result": { "id": "minecraft:oak_slab", "count": 2 }
 * }
 */
public record SawMillRecipe(Ingredient ingredient, ItemStackTemplate result) implements Recipe<SingleRecipeInput> {

    public static final MapCodec<SawMillRecipe> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Ingredient.CODEC.fieldOf("ingredient").forGetter(SawMillRecipe::ingredient),
                    ItemStackTemplate.CODEC.fieldOf("result").forGetter(SawMillRecipe::result)
            ).apply(instance, SawMillRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, SawMillRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, SawMillRecipe::ingredient,
            ItemStackTemplate.STREAM_CODEC, SawMillRecipe::result,
            SawMillRecipe::new);

    // Unlike the crusher, this must also match on the CLIENT - the Sawmill screen builds its button list there.
    @Override
    public boolean matches(SingleRecipeInput input, @NonNull Level level) {
        return ingredient.test(input.item());
    }

    @Override
    public @NonNull ItemStack assemble(@NonNull SingleRecipeInput input) {
        return result.create();
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public @NonNull String group() {
        return "sawing";
    }

    @Override
    public @NonNull RecipeSerializer<? extends Recipe<SingleRecipeInput>> getSerializer() {
        return ModCustomRecipes.SAWING_SERIALIZER.get();
    }

    @Override
    public @NonNull RecipeType<? extends Recipe<SingleRecipeInput>> getType() {
        return ModCustomRecipes.SAWING_TYPE.get();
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
    // not a recipe-book recipe: only used by the Sawmill's own screen
    public boolean isSpecial() { return true; }
}
