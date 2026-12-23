package work.lqdfxnet.lqdfxsextras.datagen;

import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import work.lqdfxnet.lqdfxsextras.lqdfxsextras;
import work.lqdfxnet.lqdfxsextras.recipe.custom.SawMillRecipe;

/*
 * Datagen builder for Sawmill recipes.
 *
 *     SawingRecipeBuilder.sawing(Ingredient.of(Items.OAK_PLANKS), Items.OAK_SLAB, 2)
 *             .save(output, "oak_slab_from_sawmill");
 */
public class SawingRecipeBuilder {

    private final Ingredient ingredient;
    private final ItemLike result;
    private final int count;

    private SawingRecipeBuilder(Ingredient ingredient, ItemLike result, int count) {
        if (count < 1) {
            throw new IllegalArgumentException("Sawmill result count must be at least 1, got " + count + " for " + result.asItem());
        }
        this.ingredient = ingredient;
        this.result = result;
        this.count = count;
    }

    public static SawingRecipeBuilder sawing(Ingredient ingredient, ItemLike result, int count) {
        return new SawingRecipeBuilder(ingredient, result, count);
    }

    // Writes the recipe to data/lqdfxsextras/recipe/&lt;name&gt;.json
    public void save(RecipeOutput output, String name) {
        ResourceKey<Recipe<?>> key = ResourceKey.create(Registries.RECIPE,
                Identifier.fromNamespaceAndPath(lqdfxsextras.MODID, name));
        // No unlock advancement: sawing recipes don't show in the recipe book
        output.accept(key, new SawMillRecipe(ingredient, new ItemStackTemplate(result.asItem().builtInRegistryHolder(), count, DataComponentPatch.EMPTY)), null);
    }
}
