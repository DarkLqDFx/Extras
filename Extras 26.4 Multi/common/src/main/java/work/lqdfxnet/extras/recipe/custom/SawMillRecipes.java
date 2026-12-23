package work.lqdfxnet.extras.recipe.custom;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import work.lqdfxnet.extras.recipe.ModCustomRecipes;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;

/**
 * <p>Looks up Sawmill recipes on either side.</p>
 *
 * <p>Since 1.21.2 the client is NOT sent recipes (vanilla only syncs a special list for the stonecutter).
 * Both loaders let a mod ask for its recipes to be synced: NeoForgeRecipeSync and FabricLqdfxsextras request
 * ours, and the client stores what it receives with setClientRecipes.</p>
 *
 * <p>Both sides sort the list the same way, so "button 3" in the screen is the same recipe on the server.</p>
 **/
public final class SawMillRecipes {

    private static final Comparator<RecipeHolder<SawMillRecipe>> ORDER =
            Comparator.comparing(holder -> holder.id().identifier().toString());

    // Filled on the client when it joins a world / after /reload. Empty when not connected.
    private static volatile List<RecipeHolder<SawMillRecipe>> clientRecipes = List.of();

    private SawMillRecipes() {
    }

    // Client: store what the server sent (called by the loader specific client code)
    public static void setClientRecipes(Collection<RecipeHolder<?>> recipes) {
        clientRecipes = filter(recipes);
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
            return filter(serverLevel.getServer().getRecipeManager().getRecipes());
        }
        return clientRecipes;
    }

    @SuppressWarnings("unchecked")
    private static List<RecipeHolder<SawMillRecipe>> filter(Collection<RecipeHolder<?>> recipes) {
        return recipes.stream()
                .filter(holder -> holder.value().getType() == ModCustomRecipes.SAWING_TYPE.get())
                .map(holder -> (RecipeHolder<SawMillRecipe>) holder)
                .sorted(ORDER)
                .toList();
    }
}
