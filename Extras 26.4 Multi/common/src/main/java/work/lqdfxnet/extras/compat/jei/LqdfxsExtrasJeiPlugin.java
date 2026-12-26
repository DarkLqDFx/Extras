package work.lqdfxnet.extras.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.types.IRecipeHolderType;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IVanillaCategoryExtensionRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.blay09.mods.balm.client.platform.event.callback.ClientTickCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import work.lqdfxnet.extras.block.ModBlocks;
import work.lqdfxnet.extras.Lqdfxsextras;
import work.lqdfxnet.extras.menu.custom.StoneCrusherScreen;
import work.lqdfxnet.extras.recipe.ModCustomRecipes;
import work.lqdfxnet.extras.recipe.custom.SawMillRecipe;
import work.lqdfxnet.extras.recipe.custom.SawMillRecipes;
import work.lqdfxnet.extras.recipe.custom.StoneCrushingRecipe;
import work.lqdfxnet.extras.recipe.custom.StoneCrushingRecipes;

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

    private static final Identifier PLUGIN_UID = Lqdfxsextras.id("jei_plugin");

    private @Nullable IJeiRuntime runtime;
    private @Nullable DustRecipes dustRecipes;
    private int dustVersion;
    private boolean listening;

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
    public void registerVanillaCategoryExtensions(IVanillaCategoryExtensionRegistration registration) {
        registration.getCraftingCategory().addExtension(ToolCoatingExample.class, new ToolCoatingExample.Extension());
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        // Synced from the server - see StoneCrushingRecipes / SawingRecipes.
        registration.addRecipes(STONE_CRUSHING.get(), StoneCrushingRecipes.clientRecipes());
        registration.addRecipes(SAWING.get(), SawMillRecipes.clientRecipes());

        // Dusts: these go on JEI's own anvil and crafting pages
        dustRecipes = null;
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null) {
            dustRecipes = new DustRecipes(registration.getVanillaRecipeFactory(), level.registryAccess(), 0);
            dustRecipes.register(registration);
        }
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        this.runtime = runtime;
        if (!listening) {
            listening = true;
            ClientTickCallback.AFTER.register(this::updateDustRecipes);
        }
    }

    @Override
    public void onRuntimeUnavailable() {
        runtime = null;
    }

    // Balm has no event for a config that comes from the server, so this compares the options each tick
    private void updateDustRecipes(Minecraft client) {
        if (runtime == null || dustRecipes == null || client.level == null) return;
        if (dustRecipes.settings.equals(DustRecipes.Settings.current())) return;

        DustRecipes updated = new DustRecipes(runtime.getJeiHelpers().getVanillaRecipeFactory(), client.level.registryAccess(), ++dustVersion);
        updated.replace(dustRecipes, runtime.getRecipeManager());
        dustRecipes = updated;
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(STONE_CRUSHING.get(), ModBlocks.STONE_CRUSHER_BLOCK.asBlock());
        // The crusher burns normal furnace fuel, so list it on JEI's furnace fuel page too.
        registration.addCraftingStation(RecipeTypes.SMELTING_FUEL, ModBlocks.STONE_CRUSHER_BLOCK.asBlock());

        registration.addCraftingStation(SAWING.get(), ModBlocks.SAWMILL.asBlock());
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        // Clicking the progress arrow in the crusher's screen opens its JEI recipes.
        // Same spot as StoneCrusherScreen#renderProgressArrow (x + 49, y + 34, 24 x 16).
        registration.addRecipeClickArea(StoneCrusherScreen.class, 49, 34, 24, 16,
                STONE_CRUSHING.get(), RecipeTypes.SMELTING_FUEL);
    }
}
