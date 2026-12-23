package work.lqdfxnet.extras.fabric.worldgen;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import work.lqdfxnet.extras.worldgen.ModPlacedFeatures;

/** Adds our ores to biomes. NeoForge reads the same list from data/lqdfxsextras/neoforge/biome_modifier: change both together. */
public class FabricOreGeneration {

    public static void initialize() {
        BiomeModifications.addFeature(BiomeSelectors.tag(BiomeTags.IS_OVERWORLD), GenerationStep.Decoration.UNDERGROUND_ORES, ModPlacedFeatures.GRANITE_QUARTZ_ORE_PLACED);
        BiomeModifications.addFeature(BiomeSelectors.tag(BiomeTags.IS_OVERWORLD), GenerationStep.Decoration.UNDERGROUND_ORES, ModPlacedFeatures.DEEPSLATE_QUARTZ_ORE_PLACED);

        addOre(ModPlacedFeatures.NETHER_COAL_ORE_PLACED, Biomes.NETHER_WASTES, Biomes.CRIMSON_FOREST);
        addOre(ModPlacedFeatures.NETHER_COPPER_ORE_PLACED, Biomes.NETHER_WASTES);
        addOre(ModPlacedFeatures.NETHER_DIAMOND_ORE_PLACED, Biomes.BASALT_DELTAS);
        addOre(ModPlacedFeatures.NETHER_EMERALD_ORE_PLACED, Biomes.WARPED_FOREST);
        addOre(ModPlacedFeatures.NETHER_IRON_ORE_PLACED, Biomes.NETHER_WASTES, Biomes.CRIMSON_FOREST, Biomes.WARPED_FOREST);
        addOre(ModPlacedFeatures.NETHER_LAPIS_ORE_PLACED, Biomes.WARPED_FOREST);
        addOre(ModPlacedFeatures.NETHER_REDSTONE_ORE_PLACED, Biomes.CRIMSON_FOREST);
    }

    @SafeVarargs
    private static void addOre(ResourceKey<PlacedFeature> ore, ResourceKey<Biome>... biomes) {
        BiomeModifications.addFeature(BiomeSelectors.includeByKey(biomes), GenerationStep.Decoration.UNDERGROUND_ORES, ore);
    }
}
