package work.lqdfxnet.lqdfxsextras.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.types.IRecipeHolderType;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.lqdfxsextras.block.ModBlocks;
import work.lqdfxnet.lqdfxsextras.lqdfxsextras;
import work.lqdfxnet.lqdfxsextras.menu.custom.StoneCrusherScreen;
import work.lqdfxnet.lqdfxsextras.recipe.ModCustomRecipes;
import work.lqdfxnet.lqdfxsextras.recipe.custom.SawMillRecipe;
import work.lqdfxnet.lqdfxsextras.recipe.custom.SawMillRecipes;
import work.lqdfxnet.lqdfxsextras.recipe.custom.StoneCrushingRecipe;
import work.lqdfxnet.lqdfxsextras.recipe.custom.StoneCrushingRecipes;

import java.util.function.Supplier;

/*
 * JEI integration. JEI finds this class through the @JeiPlugin annotation, and only loads it when JEI is
 * installed, so the mod still runs fine without JEI.
 *
 * Both categories show RecipeHolder<...> (recipe + id), like JEI's own vanilla categories, so the
 * recipe id shows in advanced tooltips (F3+H).
 */
@JeiPlugin
public class LqdfxsExtrasJeiPlugin implements IModPlugin {

    /* Deferred: our RecipeTypes come from a DeferredRegister, so they must not be touched before registration. */
    public static final Supplier<IRecipeHolderType<StoneCrushingRecipe>> STONE_CRUSHING =
            IRecipeHolderType.createDeferred(ModCustomRecipes.STONE_CRUSHING_TYPE);
    public static final Supplier<IRecipeHolderType<SawMillRecipe>> SAWING =
            IRecipeHolderType.createDeferred(ModCustomRecipes.SAWING_TYPE);

    private static final Identifier PLUGIN_UID = Identifier.fromNamespaceAndPath(lqdfxsextras.MODID, "jei_plugin");

    @Override
    public @NonNull Identifier getPluginUid() {
        return PLUGIN_UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(
                new StoneCrushingCategory(guiHelper),
                new SawingCategory(guiHelper));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        // Synced from the server - see StoneCrushingRecipes / SawingRecipes.
        registration.addRecipes(STONE_CRUSHING.get(), StoneCrushingRecipes.clientRecipes());
        registration.addRecipes(SAWING.get(), SawMillRecipes.clientRecipes());
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(STONE_CRUSHING.get(), ModBlocks.STONE_CRUSHER_BLOCK);
        // The crusher burns normal furnace fuel, so list it on JEI's furnace fuel page too.
        registration.addCraftingStation(RecipeTypes.SMELTING_FUEL, ModBlocks.STONE_CRUSHER_BLOCK);

        registration.addCraftingStation(SAWING.get(), ModBlocks.SAWMILL);
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        // Clicking the progress arrow in the crusher's screen opens its JEI recipes.
        // Same spot as StoneCrusherScreen#renderProgressArrow (x + 49, y + 34, 24 x 16).
        registration.addRecipeClickArea(StoneCrusherScreen.class, 49, 34, 24, 16,
                STONE_CRUSHING.get(), RecipeTypes.SMELTING_FUEL);
    }
}
