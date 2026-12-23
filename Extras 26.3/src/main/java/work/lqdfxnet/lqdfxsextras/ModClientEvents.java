package work.lqdfxnet.lqdfxsextras;

import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.lqdfxsextras.block.ModBlockEntities;
import work.lqdfxnet.lqdfxsextras.block.ModBlocks;
import work.lqdfxnet.lqdfxsextras.block.filteredhopper.FilteredHopperRenderer;
import work.lqdfxnet.lqdfxsextras.menu.ModMenuTypes;
import work.lqdfxnet.lqdfxsextras.menu.custom.DuctScreen;
import work.lqdfxnet.lqdfxsextras.menu.custom.FilteredHopperScreen;
import work.lqdfxnet.lqdfxsextras.menu.custom.SawmillScreen;
import work.lqdfxnet.lqdfxsextras.menu.custom.StoneCrusherScreen;
import work.lqdfxnet.lqdfxsextras.recipe.custom.SawMillRecipes;
import work.lqdfxnet.lqdfxsextras.recipe.custom.StoneCrushingRecipes;

import java.util.List;

@EventBusSubscriber(modid = lqdfxsextras.MODID, value = Dist.CLIENT)
public class ModClientEvents {
    @SubscribeEvent
    public static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.STONE_CRUSHER_MENU.get(), StoneCrusherScreen::new);
        event.register(ModMenuTypes.SAWMILL_MENU.get(), SawmillScreen::new);
        event.register(ModMenuTypes.FILTERED_HOPPER_MENU.get(), FilteredHopperScreen::new);
        event.register(ModMenuTypes.DUCT_MENU.get(), DuctScreen::new);
    }

    /** Draws the filter item spinning inside the Filtered Hopper's glass box. */
    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.FILTERED_HOPPER_BE.get(), FilteredHopperRenderer::new);
    }

    /**
     * The server sends us the Sawmill and Stone Crusher recipes (requested in SawingRecipes / StoneCrushingRecipes
     * #onDatapackSync). Keep them for the Sawmill screen and for JEI. JEI listens at LOWEST priority, so these are
     * stored before JEI reads them.
     */
    @SubscribeEvent
    public static void onRecipesReceived(RecipesReceivedEvent event) {
        SawMillRecipes.setClientRecipes(event.getRecipeMap());
        StoneCrushingRecipes.setClientRecipes(event.getRecipeMap());
    }

    @SubscribeEvent
    public static void onRegisterBlockTints(RegisterColorHandlersEvent.BlockTintSources event) {
        event.register(List.of(new BlockTintSource() {
            @Override
            public int colorInWorld(@NonNull BlockState state, @NonNull BlockAndTintGetter level, @NonNull BlockPos pos) {
                return BiomeColors.getAverageGrassColor(level, pos); // biome-aware, same as grass blocks
            }

            @Override
            public int color(@NonNull BlockState state) {
                return GrassColor.getDefaultColor(); // fallback when there's no world context
            }
        }), ModBlocks.GRASS_CARPET.get());
    }
}
