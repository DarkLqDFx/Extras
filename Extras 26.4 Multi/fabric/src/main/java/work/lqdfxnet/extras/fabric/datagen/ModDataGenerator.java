package work.lqdfxnet.extras.fabric.datagen;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import work.lqdfxnet.extras.enchantment.ModEnchantments;
import work.lqdfxnet.extras.worldgen.ModConfiguredFeatures;
import work.lqdfxnet.extras.worldgen.ModPlacedFeatures;

/**
 * Data generation for both loaders: the "fabric Data" run writes to common/src/generated/resources.
 * The NeoForge-only files (biome modifiers and the loot modifier) are handwritten in neoforge/src/main/resources.
 */
public class ModDataGenerator implements DataGeneratorEntrypoint {
    @Override
    public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
        FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();
        pack.addProvider(ModRegistryProvider::new);
        pack.addProvider(ModBlockTagProvider::new);
        pack.addProvider(ModItemTagProvider::new);
        pack.addProvider(ModEnchantmentTagProvider::new);
        pack.addProvider(ModBlockLootTableProvider::new);
        pack.addProvider(ModModelProvider::new);
        pack.addProvider(ModRecipeProvider::new);
    }

    @Override
    public void buildRegistry(RegistrySetBuilder registryBuilder) {
        registryBuilder.add(Registries.FEATURE, ModConfiguredFeatures::bootstrap)
                .add(Registries.PLACED_FEATURE, ModPlacedFeatures::bootstrap)
                .add(Registries.ENCHANTMENT, ModEnchantments::bootstrap);
    }
}
