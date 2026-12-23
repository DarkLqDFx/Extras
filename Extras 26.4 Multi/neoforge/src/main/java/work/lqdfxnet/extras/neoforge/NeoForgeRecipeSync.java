package work.lqdfxnet.extras.neoforge;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import work.lqdfxnet.extras.Lqdfxsextras;
import work.lqdfxnet.extras.recipe.ModCustomRecipes;

/** Server: send our recipe types to clients. NeoForgeLqdfxsextrasClient stores them. */
@EventBusSubscriber(modid = Lqdfxsextras.MOD_ID)
public class NeoForgeRecipeSync {

    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        event.sendRecipes(ModCustomRecipes.SAWING_TYPE.get(), ModCustomRecipes.STONE_CRUSHING_TYPE.get());
    }
}
