package work.lqdfxnet.extras.fabric.datagen;

import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import work.lqdfxnet.extras.Lqdfxsextras;
import work.lqdfxnet.extras.recipe.custom.CrushingFortune;
import work.lqdfxnet.extras.recipe.custom.CrushingResult;
import work.lqdfxnet.extras.recipe.custom.StoneCrushingRecipe;

import java.util.ArrayList;
import java.util.List;

/**
 * Datagen builder for Stone Crusher recipes. Works unchanged on 26.1.2 and 26.3.
 *
 * <pre>
 * StoneCrushingRecipeBuilder.crushing(Ingredient.of(Items.IRON_ORE))
 *         .result(Items.GRAVEL)                         // always 1
 *         .result(ModItems.IRON_DUST, 2)                // always exactly 2
 *         .result(ModItems.COPPER_DUST, 4, 10)          // always 4-10
 *         .chance(ModItems.IRON_DUST, 0.15F)            // 15% bonus roll of 1
 *         .chance(ModItems.COPPER_DUST, 2, 5, 0.15F)    // 15% bonus roll of 2-5
 *         .fortune(Items.RAW_COPPER, 2, 5, CrushingFortune.ORE_DROPS)  // 2-5, raised by the dimension's Fortune level
 *         .save(output, "iron_ore_crushing");
 * </pre>
 *
 * Produces the JSON files:
 * { "type": "lqdfxsextras:stone_crushing", "ingredient": ..., "processing_time": 200,
 *   "results": [ { "id": ..., "min": ..., "max": ..., "chance": ..., "fortune": ... } ] }
 */
public class StoneCrushingRecipeBuilder {

    private final Ingredient ingredient;
    private int processingTime = StoneCrushingRecipe.DEFAULT_PROCESSING_TIME;
    private final List<CrushingResult> results = new ArrayList<>();

    private StoneCrushingRecipeBuilder(Ingredient ingredient) {
        this.ingredient = ingredient;
    }

    public static StoneCrushingRecipeBuilder crushing(Ingredient ingredient) {
        return new StoneCrushingRecipeBuilder(ingredient);
    }

    // Ticks to crush one input (default 200 = 10 seconds, same as a furnace)
    public StoneCrushingRecipeBuilder time(int ticks) {
        if (ticks <= 0) throw new IllegalArgumentException("Processing time must be positive, got " + ticks);
        this.processingTime = ticks;
        return this;
    }

    // Guaranteed results (chance 1.0)
    public StoneCrushingRecipeBuilder result(ItemLike item) {
        return add(item, 1, 1, 1.0F);
    }

    public StoneCrushingRecipeBuilder result(ItemLike item, int count) {
        return add(item, count, count, 1.0F);
    }

    public StoneCrushingRecipeBuilder result(ItemLike item, int min, int max) {
        return add(item, min, max, 1.0F);
    }

    // Bonus rolls (only drop if the chance roll succeeds)
    public StoneCrushingRecipeBuilder chance(ItemLike item, float chance) {
        return add(item, 1, 1, chance);
    }

    public StoneCrushingRecipeBuilder chance(ItemLike item, int min, int max, float chance) {
        return add(item, min, max, chance);
    }

    // Base amount without Fortune. The crusher's dimension decides the Fortune level, see CrushingFortune.
    public StoneCrushingRecipeBuilder fortune(ItemLike item, int min, int max, CrushingFortune fortune) {
        return add(item, min, max, 1.0F, fortune);
    }

    private StoneCrushingRecipeBuilder add(ItemLike item, int min, int max, float chance) {
        return add(item, min, max, chance, CrushingFortune.NONE);
    }

    private StoneCrushingRecipeBuilder add(ItemLike item, int min, int max, float chance, CrushingFortune fortune) {
        if (min < 1 || max < min) {
            throw new IllegalArgumentException("Bad count " + min + "-" + max + " for " + item.asItem());
        }
        if (chance <= 0.0F || chance > 1.0F) {
            throw new IllegalArgumentException("Chance must be in (0, 1], got " + chance + " for " + item.asItem());
        }
        results.add(new CrushingResult(item.asItem().builtInRegistryHolder(), min, max, chance, fortune));
        return this;
    }

    // Writes the recipe to data/lqdfxsextras/recipe/&lt;name&gt;.json */
    public void save(RecipeOutput output, String name) {
        if (results.isEmpty()) {
            throw new IllegalStateException("Crushing recipe " + name + " has no results");
        }
        ResourceKey<Recipe<?>> key = ResourceKey.create(Registries.RECIPE,
                Lqdfxsextras.id(name));
        // No unlock advancement: crushing recipes don't show in the recipe book
        output.accept(key, new StoneCrushingRecipe(ingredient, processingTime, List.copyOf(results)), null);
    }
}
