package work.lqdfxnet.extras.recipe.custom;

import net.minecraft.world.item.crafting.RecipeHolder;
import work.lqdfxnet.extras.recipe.ModCustomRecipes;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;

/**
 * <p>Client copy of the Stone Crusher recipes.</p>
 *
 * <p>The crusher itself only needs its recipes on the server, but JEI runs on the client, and since 1.21.2
 * the client isn't sent recipes unless a mod asks for them. Same trick as {@link SawMillRecipes}.</p>
 */
public final class StoneCrushingRecipes {

    private static final Comparator<RecipeHolder<StoneCrushingRecipe>> ORDER =
            Comparator.comparing(holder -> holder.id().identifier().toString());

    /** Filled on the client when it joins a world / after /reload. Empty when not connected. */
    private static volatile List<RecipeHolder<StoneCrushingRecipe>> clientRecipes = List.of();

    private StoneCrushingRecipes() {
    }

    /* Client: store what the server sent (called by the loader specific client code) */
    public static void setClientRecipes(Collection<RecipeHolder<?>> recipes) {
        clientRecipes = filter(recipes);
    }

    /** The recipes the client received from the server, sorted by id. */
    public static List<RecipeHolder<StoneCrushingRecipe>> clientRecipes() {
        return clientRecipes;
    }

    @SuppressWarnings("unchecked")
    private static List<RecipeHolder<StoneCrushingRecipe>> filter(Collection<RecipeHolder<?>> recipes) {
        return recipes.stream()
                .filter(holder -> holder.value().getType() == ModCustomRecipes.STONE_CRUSHING_TYPE.get())
                .map(holder -> (RecipeHolder<StoneCrushingRecipe>) holder)
                .sorted(ORDER)
                .toList();
    }
}
