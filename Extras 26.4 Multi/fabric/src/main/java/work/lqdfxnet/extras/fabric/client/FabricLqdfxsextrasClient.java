package work.lqdfxnet.extras.fabric.client;

import net.blay09.mods.balm.client.BalmClient;
import net.blay09.mods.balm.fabric.platform.runtime.FabricLoadContext;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.recipe.v1.sync.ClientRecipeSynchronizedEvent;
import work.lqdfxnet.extras.Lqdfxsextras;
import work.lqdfxnet.extras.client.LqdfxsextrasClient;
import work.lqdfxnet.extras.recipe.custom.SawMillRecipes;
import work.lqdfxnet.extras.recipe.custom.StoneCrushingRecipes;

public class FabricLqdfxsextrasClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BalmClient.initializeMod(Lqdfxsextras.MOD_ID, FabricLoadContext.INSTANCE, LqdfxsextrasClient::initialize);

        // Keep the synced recipes for the Sawmill screen and for JEI
        ClientRecipeSynchronizedEvent.EVENT.register((client, recipes) -> {
            SawMillRecipes.setClientRecipes(recipes.recipes());
            StoneCrushingRecipes.setClientRecipes(recipes.recipes());
        });
    }
}
