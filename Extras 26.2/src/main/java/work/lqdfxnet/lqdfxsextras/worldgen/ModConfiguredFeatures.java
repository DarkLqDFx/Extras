package work.lqdfxnet.lqdfxsextras.worldgen;

import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import work.lqdfxnet.lqdfxsextras.block.ModBlocks;
import work.lqdfxnet.lqdfxsextras.lqdfxsextras;

public class ModConfiguredFeatures {
    /* Overworld Ores */
    public static final ResourceKey<ConfiguredFeature<?, ?>> STONE_QUARTZ_ORE_KEY = registerKey("stone_quartz_ore_key");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DEEPSLATE_QUARTZ_ORE_KEY = registerKey("deepslate_quartz_ore_key");

    /* Nether Ores */
    public static final ResourceKey<ConfiguredFeature<?, ?>> NETHER_COAL_ORE_KEY = registerKey("nether_coal_ore_key");
    public static final ResourceKey<ConfiguredFeature<?, ?>> NETHER_COPPER_ORE_KEY = registerKey("nether_copper_ore_key");
    public static final ResourceKey<ConfiguredFeature<?, ?>> NETHER_DIAMOND_ORE_KEY = registerKey("nether_diamond_ore_key");
    public static final ResourceKey<ConfiguredFeature<?, ?>> NETHER_EMERALD_ORE_KEY = registerKey("nether_emerald_ore_key");
    public static final ResourceKey<ConfiguredFeature<?, ?>> NETHER_IRON_ORE_KEY = registerKey("nether_iron_ore_key");
    public static final ResourceKey<ConfiguredFeature<?, ?>> NETHER_LAPIS_ORE_KEY = registerKey("nether_lapis_ore_key");
    public static final ResourceKey<ConfiguredFeature<?, ?>> NETHER_REDSTONE_ORE_KEY = registerKey("nether_redstone_ore_key");

    /* End Ores */


    public static void bootstrap(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        // size = vein (blocks max)
        /* Overworld Ores */
        register(context, STONE_QUARTZ_ORE_KEY, Feature.ORE, new OreConfiguration(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), ModBlocks.STONE_QUARTZ_ORE.get().defaultBlockState(), 8));
        register(context, DEEPSLATE_QUARTZ_ORE_KEY, Feature.ORE, new OreConfiguration(new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES), ModBlocks.DEEPSLATE_QUARTZ_ORE.get().defaultBlockState(), 6));

        /* Nether Ores */
        register(context, NETHER_COAL_ORE_KEY, Feature.ORE, new OreConfiguration(new TagMatchTest(BlockTags.BASE_STONE_NETHER), ModBlocks.NETHER_COAL_ORE.get().defaultBlockState(), 12));
        register(context, NETHER_COPPER_ORE_KEY, Feature.ORE, new OreConfiguration(new TagMatchTest(BlockTags.BASE_STONE_NETHER), ModBlocks.NETHER_COPPER_ORE.get().defaultBlockState(), 10));
        register(context, NETHER_DIAMOND_ORE_KEY, Feature.ORE, new OreConfiguration(new BlockMatchTest(Blocks.BASALT), ModBlocks.NETHER_DIAMOND_ORE.get().defaultBlockState(), 4));
        register(context, NETHER_EMERALD_ORE_KEY, Feature.ORE, new OreConfiguration(new TagMatchTest(BlockTags.BASE_STONE_NETHER), ModBlocks.NETHER_EMERALD_ORE.get().defaultBlockState(), 3));
        register(context, NETHER_IRON_ORE_KEY, Feature.ORE, new OreConfiguration(new TagMatchTest(BlockTags.BASE_STONE_NETHER), ModBlocks.NETHER_IRON_ORE.get().defaultBlockState(), 8));
        register(context, NETHER_LAPIS_ORE_KEY, Feature.ORE, new OreConfiguration(new TagMatchTest(BlockTags.BASE_STONE_NETHER), ModBlocks.NETHER_LAPIS_ORE.get().defaultBlockState(), 7));
        register(context, NETHER_REDSTONE_ORE_KEY, Feature.ORE, new OreConfiguration(new TagMatchTest(BlockTags.BASE_STONE_NETHER), ModBlocks.NETHER_REDSTONE_ORE.get().defaultBlockState(), 6));

    }

    public static ResourceKey<ConfiguredFeature<?, ?>> registerKey(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, Identifier.fromNamespaceAndPath(lqdfxsextras.MODID, name));
    }

    public static <FC extends FeatureConfiguration, F extends Feature<FC>> void register(BootstrapContext<ConfiguredFeature<?, ?>> context,
                                                                                         ResourceKey<ConfiguredFeature<?, ?>> key, F feature, FC configuration) {
        context.register(key, new ConfiguredFeature<>(feature, configuration));
    }

}
