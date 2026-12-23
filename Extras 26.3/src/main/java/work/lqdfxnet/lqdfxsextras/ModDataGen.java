package work.lqdfxnet.lqdfxsextras;

import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import work.lqdfxnet.lqdfxsextras.datagen.*;
import work.lqdfxnet.lqdfxsextras.enchantment.ModEnchantments;
import work.lqdfxnet.lqdfxsextras.worldgen.ModBiomeModifiers;
import work.lqdfxnet.lqdfxsextras.worldgen.ModConfiguredFeatures;
import work.lqdfxnet.lqdfxsextras.worldgen.ModPlacedFeatures;

@EventBusSubscriber(modid = lqdfxsextras.MODID)
public class ModDataGen {

    @SubscribeEvent
    public static void gatherRegistries(GatherDataRegistryEntriesEvent event) {
        event.add(Registries.FEATURE, ModConfiguredFeatures::bootstrap)
                .add(Registries.PLACED_FEATURE, ModPlacedFeatures::bootstrap)
                .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ModBiomeModifiers::bootstrap)
                .add(Registries.ENCHANTMENT, ModEnchantments::bootstrap)
                .lootTable(new LootTableProvider.SubProviderEntry(ModBlockLootTableProvider::new, LootContextParamSets.BLOCK));

        event.gatherFor("minecraft", lqdfxsextras.MODID)
                .recipe(ModRecipeProvider::new);
    }

    @SubscribeEvent
    public static void gatherClientData(GatherDataEvent.Client event) {
        event.createProvider(ModModelProvider::new);
        // Tag Providers
        event.createProvider(ModBlockTagProvider::new);
        event.createProvider(ModItemTagProvider::new);
        event.createProvider((ModEnchantmentTagProvider::new));
        // Loot Providers
        event.createProvider(ModGlobalLootModifierProvider::new);

    }
}
