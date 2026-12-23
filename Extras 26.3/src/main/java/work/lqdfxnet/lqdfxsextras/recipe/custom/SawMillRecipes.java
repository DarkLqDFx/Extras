package work.lqdfxnet.lqdfxsextras.recipe.custom;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import work.lqdfxnet.lqdfxsextras.lqdfxsextras;
import work.lqdfxnet.lqdfxsextras.recipe.ModCustomRecipes;

import java.util.Comparator;
import java.util.List;

/**
 * <p>Looks up Sawmill recipes on either side.</p>
 *
 * <p>Since 1.21.2 the client is NOT sent recipes (vanilla only syncs a special list for the stonecutter).
 * NeoForge lets a mod ask for whole recipe types to be synced: we request ours in OnDatapackSyncEvent, and
 * the client stores what it receives (ModClientEvents -> RecipesReceivedEvent -> setClientRecipes).</p>
 *
 * <p>Both sides sort the list the same way, so "button 3" in the screen is the same recipe on the server.</p>
 **/
@EventBusSubscriber(modid = lqdfxsextras.MODID)
public final class SawMillRecipes {

    private static final Comparator<RecipeHolder<SawMillRecipe>> ORDER =
            Comparator.comparing(holder -> holder.id().identifier().toString());

    // Filled on the client when it joins a world / after /reload. Empty when not connected.
    private static volatile List<RecipeHolder<SawMillRecipe>> clientRecipes = List.of();

    private SawMillRecipes() {
    }

    // Server: send our recipe type to clients
    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        event.sendRecipes(ModCustomRecipes.SAWING_TYPE.get());
    }

    // Client: store what the server sent (called from ModClientEvents)
    public static void setClientRecipes(RecipeMap recipeMap) {
        clientRecipes = filter(recipeMap);
    }

    // Either side
    // All recipes that accept this item, in a stable order.
    public static List<RecipeHolder<SawMillRecipe>> forInput(Level level, ItemStack input) {
        if (input.isEmpty()) {
            return List.of();
        }
        return all(level).stream()
                .filter(holder -> holder.value().ingredient().test(input))
                .toList();
    }

    public static boolean acceptsInput(Level level, ItemStack input) {
        return !forInput(level, input).isEmpty();
    }

    // The recipes the client received from the server, sorted by id. Used by the JEI plugin.
    public static List<RecipeHolder<SawMillRecipe>> clientRecipes() {
        return clientRecipes;
    }

    private static List<RecipeHolder<SawMillRecipe>> all(Level level) {
        if (level instanceof ServerLevel serverLevel) {
            return filter(serverLevel.getServer().getRecipeManager().recipeMap());
        }
        return clientRecipes;
    }

    @SuppressWarnings("unchecked")
    private static List<RecipeHolder<SawMillRecipe>> filter(RecipeMap recipeMap) {
        return recipeMap.values().stream()
                .filter(holder -> holder.value().getType() == ModCustomRecipes.SAWING_TYPE.get())
                .map(holder -> (RecipeHolder<SawMillRecipe>) holder)
                .sorted(ORDER)
                .toList();
    }
}
