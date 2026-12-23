package work.lqdfxnet.extras.fabric;

import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.fabric.platform.runtime.FabricLoadContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization;
import net.minecraft.core.registries.BuiltInRegistries;
import work.lqdfxnet.extras.Lqdfxsextras;
import work.lqdfxnet.extras.creativetab.ModCreativeModeTabs;
import work.lqdfxnet.extras.fabric.loot.FabricLootDrops;
import work.lqdfxnet.extras.fabric.worldgen.FabricOreGeneration;
import work.lqdfxnet.extras.recipe.ModCustomRecipes;
import work.lqdfxnet.extras.tweaks.DefaultComponentTweaks;
import work.lqdfxnet.extras.tweaks.misc.MobSpawning;

public class FabricLqdfxsextras implements ModInitializer {
    @Override
    public void onInitialize() {
        Balm.initializeMod(Lqdfxsextras.MOD_ID, FabricLoadContext.INSTANCE, Lqdfxsextras::initialize);

        DefaultItemComponentEvents.MODIFY.register(context ->
                context.modify(DefaultComponentTweaks::appliesTo, DefaultComponentTweaks::apply));

        CreativeModeTabEvents.MODIFY_OUTPUT_ALL.register((tab, output) -> {
            if (BuiltInRegistries.CREATIVE_MODE_TAB.getResourceKey(tab).filter(ModCreativeModeTabs::isRedstoneTab).isPresent()) {
                ModCreativeModeTabs.addToRedstoneTab(output);
            }
        });

        ServerEntityEvents.ALLOW_LOAD.register((entity, level, spawnReason, loadedFromDisk) -> MobSpawning.allowJoin(entity));

        // Send our recipes to clients. FabricLqdfxsextrasClient stores them
        RecipeSynchronization.synchronizeRecipeSerializer(ModCustomRecipes.SAWING_SERIALIZER.get());
        RecipeSynchronization.synchronizeRecipeSerializer(ModCustomRecipes.STONE_CRUSHING_SERIALIZER.get());

        FabricLootDrops.initialize();
        FabricOreGeneration.initialize();
    }
}
