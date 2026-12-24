package work.lqdfxnet.extras.fabric.worldgen;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.levelgen.GenerationStep;
import work.lqdfxnet.extras.worldgen.ModPlacedFeatures;

/** Adds our ores to biomes. NeoForge reads the same list from data/lqdfxsextras/neoforge/biome_modifier: change both together. */
public class FabricOreGeneration {

    public static void initialize() {
        BiomeModifications.addFeature(BiomeSelectors.tag(BiomeTags.IS_OVERWORLD), GenerationStep.Decoration.UNDERGROUND_ORES, ModPlacedFeatures.GRANITE_QUARTZ_ORE_PLACED);
        BiomeModifications.addFeature(BiomeSelectors.tag(BiomeTags.IS_OVERWORLD), GenerationStep.Decoration.UNDERGROUND_ORES, ModPlacedFeatures.DEEPSLATE_QUARTZ_ORE_PLACED);
    }
}
