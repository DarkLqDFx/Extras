package work.lqdfxnet.lqdfxsextras.recipe.custom;

import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import work.lqdfxnet.lqdfxsextras.lqdfxsextras;
import work.lqdfxnet.lqdfxsextras.recipe.ModCustomRecipes;

import java.util.Comparator;
import java.util.List;

/**
 * <p>Client copy of the Stone Crusher recipes.</p>
 *
 * <p>The crusher itself only needs its recipes on the server, but JEI runs on the client, and since 1.21.2
 * the client isn't sent recipes unless a mod asks for them. Same trick as SawingRecipes: request our type
 * in OnDatapackSyncEvent, store what arrives (ModClientEvents -> RecipesReceivedEvent -> setClientRecipes).</p>
 */
@EventBusSubscriber(modid = lqdfxsextras.MODID)
public final class StoneCrushingRecipes {

    private static final Comparator<RecipeHolder<StoneCrushingRecipe>> ORDER =
            Comparator.comparing(holder -> holder.id().identifier().toString());

    /** Filled on the client when it joins a world / after /reload. Empty when not connected. */
    private static volatile List<RecipeHolder<StoneCrushingRecipe>> clientRecipes = List.of();

    private StoneCrushingRecipes() {
    }

    /* Server: send our recipe type to clients */
    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        event.sendRecipes(ModCustomRecipes.STONE_CRUSHING_TYPE.get());
    }

    /* Client: store what the server sent (called from ModClientEvents) */
    public static void setClientRecipes(RecipeMap recipeMap) {
        clientRecipes = filter(recipeMap);
    }

    /** The recipes the client received from the server, sorted by id. */
    public static List<RecipeHolder<StoneCrushingRecipe>> clientRecipes() {
        return clientRecipes;
    }

    @SuppressWarnings("unchecked")
    private static List<RecipeHolder<StoneCrushingRecipe>> filter(RecipeMap recipeMap) {
        return recipeMap.values().stream()
                .filter(holder -> holder.value().getType() == ModCustomRecipes.STONE_CRUSHING_TYPE.get())
                .map(holder -> (RecipeHolder<StoneCrushingRecipe>) holder)
                .sorted(ORDER)
                .toList();
    }
}
