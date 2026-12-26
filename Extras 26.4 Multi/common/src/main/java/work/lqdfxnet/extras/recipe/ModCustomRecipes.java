package work.lqdfxnet.extras.recipe;

import net.blay09.mods.balm.world.item.crafting.BalmRecipeTypeRegistrar;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import work.lqdfxnet.extras.dust.ToolCoatingRecipe;
import work.lqdfxnet.extras.recipe.custom.BackpackUpgradeRecipe;
import work.lqdfxnet.extras.recipe.custom.SawMillRecipe;
import work.lqdfxnet.extras.recipe.custom.StoneCrushingRecipe;

import java.util.function.Supplier;

public class ModCustomRecipes {
    public static Supplier<RecipeSerializer<StoneCrushingRecipe>> STONE_CRUSHING_SERIALIZER;
    public static Supplier<RecipeType<StoneCrushingRecipe>> STONE_CRUSHING_TYPE;

    /* Sawmill */
    public static Supplier<RecipeSerializer<SawMillRecipe>> SAWING_SERIALIZER;
    public static Supplier<RecipeType<SawMillRecipe>> SAWING_TYPE;

    /* Tool coatings: crafting grid */
    public static Supplier<RecipeSerializer<ToolCoatingRecipe>> TOOL_COATING_SERIALIZER;

    /* Backpack upgrade: crafting grid */
    public static Supplier<RecipeSerializer<BackpackUpgradeRecipe>> BACKPACK_UPGRADE_SERIALIZER;

    public static void initialize(BalmRecipeTypeRegistrar recipes) {
        STONE_CRUSHING_SERIALIZER = recipes.registerSerializer("stone_crushing",
                id -> new RecipeSerializer<>(StoneCrushingRecipe.CODEC, StoneCrushingRecipe.STREAM_CODEC)).asSupplier();
        STONE_CRUSHING_TYPE = recipes.register("stone_crushing", id -> new RecipeType<StoneCrushingRecipe>() {
            @Override
            public String toString() {
                return "stone_crushing";
            }
        }).asSupplier();

        SAWING_SERIALIZER = recipes.registerSerializer("sawing",
                id -> new RecipeSerializer<>(SawMillRecipe.CODEC, SawMillRecipe.STREAM_CODEC)).asSupplier();
        SAWING_TYPE = recipes.register("sawing", id -> new RecipeType<SawMillRecipe>() {
            @Override
            public String toString() {
                return "sawing";
            }
        }).asSupplier();

        TOOL_COATING_SERIALIZER = recipes.registerSerializer("tool_coating",
                id -> new RecipeSerializer<>(ToolCoatingRecipe.CODEC, ToolCoatingRecipe.STREAM_CODEC)).asSupplier();

        BACKPACK_UPGRADE_SERIALIZER = recipes.registerSerializer("backpack_upgrade",
                id -> new RecipeSerializer<>(BackpackUpgradeRecipe.CODEC, BackpackUpgradeRecipe.STREAM_CODEC)).asSupplier();
    }
}
