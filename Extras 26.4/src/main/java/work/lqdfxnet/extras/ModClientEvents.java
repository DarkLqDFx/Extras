package work.lqdfxnet.extras;

import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.extras.block.ModBlocks;
import work.lqdfxnet.extras.recipe.custom.SawMillRecipes;
import work.lqdfxnet.extras.recipe.custom.StoneCrushingRecipes;
import work.lqdfxnet.extras.lqdfxsextras;

import java.util.List;

@EventBusSubscriber(modid = lqdfxsextras.MODID, value = Dist.CLIENT)
public class ModClientEvents {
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
