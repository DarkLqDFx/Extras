package work.lqdfxnet.lqdfxsextras.worldgen;

import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import work.lqdfxnet.lqdfxsextras.lqdfxsextras;

public class ModBiomeModifiers {
    public static final ResourceKey<BiomeModifier> ADD_OVERWORLD_ORES = registerKey("add_overworld_ores");

    public static final ResourceKey<BiomeModifier> ADD_NETHER_COAL_ORES = registerKey("add_nether_coal_ores");
    public static final ResourceKey<BiomeModifier> ADD_NETHER_COPPER_ORES = registerKey("add_nether_copper_ores");
    public static final ResourceKey<BiomeModifier> ADD_NETHER_DIAMOND_ORES = registerKey("add_nether_diamond_ores");
    public static final ResourceKey<BiomeModifier> ADD_NETHER_EMERALD_ORES = registerKey("add_nether_emerald_ores");
    public static final ResourceKey<BiomeModifier> ADD_NETHER_IRON_ORES = registerKey("add_nether_iron_ores");
    public static final ResourceKey<BiomeModifier> ADD_NETHER_LAPIS_ORES = registerKey("add_nether_lapis_ores");
    public static final ResourceKey<BiomeModifier> ADD_NETHER_REDSTONE_ORES = registerKey("add_nether_redstone_ores");


    public static final ResourceKey<BiomeModifier> ADD_END_ORES = registerKey("add_end_ores");

    public static void bootstrap(BootstrapContext<BiomeModifier> context) {
        var placedFeatures = context.lookup(Registries.PLACED_FEATURE);
        var biomes = context.lookup(Registries.BIOME);

        context.register(ADD_OVERWORLD_ORES,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                        HolderSet.direct(
                                placedFeatures.getOrThrow(ModPlacedFeatures.GRANITE_QUARTZ_ORE_PLACED),
                                placedFeatures.getOrThrow(ModPlacedFeatures.DEEPSLATE_QUARTZ_ORE_PLACED)),
                        GenerationStep.Decoration.UNDERGROUND_ORES));


        context.register(ADD_NETHER_COAL_ORES,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        //COAL
                        HolderSet.direct(biomes.getOrThrow(Biomes.NETHER_WASTES), biomes.getOrThrow(Biomes.CRIMSON_FOREST)),
                        HolderSet.direct((placedFeatures.getOrThrow(ModPlacedFeatures.NETHER_COAL_ORE_PLACED))),
                        GenerationStep.Decoration.UNDERGROUND_ORES)

        );

        context.register(ADD_NETHER_COPPER_ORES,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        // COPPER
                        HolderSet.direct(biomes.getOrThrow(Biomes.NETHER_WASTES)),
                        HolderSet.direct((placedFeatures.getOrThrow(ModPlacedFeatures.NETHER_COPPER_ORE_PLACED))),
                        GenerationStep.Decoration.UNDERGROUND_ORES)

        );

        context.register(ADD_NETHER_DIAMOND_ORES,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        // DIAMONDS
                        HolderSet.direct(biomes.getOrThrow(Biomes.BASALT_DELTAS)),
                        HolderSet.direct((placedFeatures.getOrThrow(ModPlacedFeatures.NETHER_DIAMOND_ORE_PLACED))),
                        GenerationStep.Decoration.UNDERGROUND_ORES)
        );

        context.register(ADD_NETHER_EMERALD_ORES,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        // EMERALDS
                        HolderSet.direct(biomes.getOrThrow(Biomes.WARPED_FOREST)),
                        HolderSet.direct((placedFeatures.getOrThrow(ModPlacedFeatures.NETHER_EMERALD_ORE_PLACED))),
                        GenerationStep.Decoration.UNDERGROUND_ORES)
        );

        context.register(ADD_NETHER_IRON_ORES,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        // IRON
                        HolderSet.direct(biomes.getOrThrow(Biomes.NETHER_WASTES), biomes.getOrThrow(Biomes.CRIMSON_FOREST), biomes.getOrThrow(Biomes.WARPED_FOREST)),
                        HolderSet.direct((placedFeatures.getOrThrow(ModPlacedFeatures.NETHER_IRON_ORE_PLACED))),
                        GenerationStep.Decoration.UNDERGROUND_ORES)
        );

        context.register(ADD_NETHER_LAPIS_ORES,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        // LAPIS
                        HolderSet.direct(biomes.getOrThrow(Biomes.WARPED_FOREST)),
                        HolderSet.direct((placedFeatures.getOrThrow(ModPlacedFeatures.NETHER_LAPIS_ORE_PLACED))),
                        GenerationStep.Decoration.UNDERGROUND_ORES)
        );

        context.register(ADD_NETHER_REDSTONE_ORES,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        // REDSTONE
                        HolderSet.direct(biomes.getOrThrow(Biomes.CRIMSON_FOREST)),
                        HolderSet.direct((placedFeatures.getOrThrow(ModPlacedFeatures.NETHER_REDSTONE_ORE_PLACED))),
                        GenerationStep.Decoration.UNDERGROUND_ORES)
        );


    }


    private static ResourceKey<BiomeModifier> registerKey(String name) {
        return ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, Identifier.fromNamespaceAndPath(lqdfxsextras.MODID, name));
    }

}