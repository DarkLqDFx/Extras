package work.lqdfxnet.lqdfxsextras.recipe;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import work.lqdfxnet.lqdfxsextras.lqdfxsextras;
import work.lqdfxnet.lqdfxsextras.recipe.custom.SawMillRecipe;
import work.lqdfxnet.lqdfxsextras.recipe.custom.StoneCrushingRecipe;

public class ModCustomRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, lqdfxsextras.MODID);

    public static final DeferredRegister<RecipeType<?>> TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, lqdfxsextras.MODID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<StoneCrushingRecipe>> STONE_CRUSHING_SERIALIZER =
            SERIALIZERS.register("stone_crushing", () -> new RecipeSerializer<>(StoneCrushingRecipe.CODEC, StoneCrushingRecipe.STREAM_CODEC));

    public static final DeferredHolder<RecipeType<?>, RecipeType<StoneCrushingRecipe>> STONE_CRUSHING_TYPE =
            TYPES.register("stone_crushing", () -> new RecipeType<StoneCrushingRecipe>() {
                @Override
                public String toString() {
                    return "stone_crushing";
                }
            });

    /* Sawmill */
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SawMillRecipe>> SAWING_SERIALIZER =
            SERIALIZERS.register("sawing", () -> new RecipeSerializer<>(SawMillRecipe.CODEC, SawMillRecipe.STREAM_CODEC));

    public static final DeferredHolder<RecipeType<?>, RecipeType<SawMillRecipe>> SAWING_TYPE =
            TYPES.register("sawing", () -> new RecipeType<SawMillRecipe>() {
                @Override
                public String toString() {
                    return "sawing";
                }
            });

    public static void register(IEventBus eventBus) {
        SERIALIZERS.register(eventBus);
        TYPES.register(eventBus);
    }

}
