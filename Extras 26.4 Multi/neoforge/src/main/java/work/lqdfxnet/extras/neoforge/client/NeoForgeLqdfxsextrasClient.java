package work.lqdfxnet.extras.neoforge.client;

import net.blay09.mods.balm.client.BalmClient;
import net.blay09.mods.balm.neoforge.platform.runtime.NeoForgeLoadContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;
import net.neoforged.neoforge.common.NeoForge;
import work.lqdfxnet.extras.Lqdfxsextras;
import work.lqdfxnet.extras.client.LqdfxsextrasClient;
import work.lqdfxnet.extras.recipe.custom.SawMillRecipes;
import work.lqdfxnet.extras.recipe.custom.StoneCrushingRecipes;

@Mod(value = Lqdfxsextras.MOD_ID, dist = Dist.CLIENT)
public class NeoForgeLqdfxsextrasClient {

    public NeoForgeLqdfxsextrasClient(ModContainer modContainer, IEventBus modEventBus) {
        final var context = new NeoForgeLoadContext(modContainer, modEventBus);
        BalmClient.initializeMod(Lqdfxsextras.MOD_ID, context, LqdfxsextrasClient::initialize);

        NeoForge.EVENT_BUS.addListener(NeoForgeLqdfxsextrasClient::onRecipesReceived);
    }

    /**
     * The server sends us the Sawmill and Stone Crusher recipes (requested in NeoForgeRecipeSync). Keep them for the
     * Sawmill screen and for JEI. JEI listens at LOWEST priority, so these are stored before JEI reads them.
     */
    private static void onRecipesReceived(RecipesReceivedEvent event) {
        SawMillRecipes.setClientRecipes(event.getRecipeMap().values());
        StoneCrushingRecipes.setClientRecipes(event.getRecipeMap().values());
    }
}
