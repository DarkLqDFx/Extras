package work.lqdfxnet.lqdfxsextras.worldgen;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import work.lqdfxnet.lqdfxsextras.lqdfxsextras;

import java.util.List;

public class ModPlacedFeatures {
    /* Overworld Ores */
    public static final ResourceKey<PlacedFeature> STONE_QUARTZ_ORE_PLACED = registerKey("stone_quartz_ore_placed");
    public static final ResourceKey<PlacedFeature> DEEPSLATE_QUARTZ_ORE_PLACED = registerKey("deepslate_quartz_ore_placed");

    /* Nether Ores */
    public static final ResourceKey<PlacedFeature> NETHER_COAL_ORE_PLACED = registerKey("nether_coal_ore_placed");
    public static final ResourceKey<PlacedFeature> NETHER_COPPER_ORE_PLACED = registerKey("nether_copper_ore_placed");
    public static final ResourceKey<PlacedFeature> NETHER_DIAMOND_ORE_PLACED = registerKey("nether_diamond_ore_placed");
    public static final ResourceKey<PlacedFeature> NETHER_EMERALD_ORE_PLACED = registerKey("nether_emerald_ore_placed");
    public static final ResourceKey<PlacedFeature> NETHER_IRON_ORE_PLACED = registerKey("nether_iron_ore_placed");
    public static final ResourceKey<PlacedFeature> NETHER_LAPIS_ORE_PLACED = registerKey("nether_lapis_ore_placed");
    public static final ResourceKey<PlacedFeature> NETHER_REDSTONE_ORE_PLACED = registerKey("nether_redstone_ore_placed");

    /* End Ores */


    public static void bootstrap(BootstrapContext<PlacedFeature> context) {
        var configuredFeatures = context.lookup(Registries.CONFIGURED_FEATURE);
        // count = attempts per chunk
        register(context, STONE_QUARTZ_ORE_PLACED, configuredFeatures.getOrThrow(ModConfiguredFeatures.STONE_QUARTZ_ORE_KEY),
                ModOrePlacements.absoluteOrePlacement(10, true, -24, 56));

//        register(context, DEEPSLATE_QUARTZ_ORE_PLACED, configuredFeatures.getOrThrow(ModConfiguredFeatures.DEEPSLATE_QUARTZ_ORE_KEY),
//                ModOrePlacements.customOrePlacement(
//                        6,
//                        HeightRangePlacement.triangle(VerticalAnchor.aboveBottom(12), VerticalAnchor.absolute(56))));
        register(context, DEEPSLATE_QUARTZ_ORE_PLACED, configuredFeatures.getOrThrow(ModConfiguredFeatures.DEEPSLATE_QUARTZ_ORE_KEY),
                ModOrePlacements.absoluteOrePlacement(6, true, 12, 56));

        String nameOre = NETHER_COAL_ORE_PLACED.identifier().toString();
        register(context, NETHER_COAL_ORE_PLACED, configuredFeatures.getOrThrow(ModConfiguredFeatures.NETHER_COAL_ORE_KEY),
                ModOrePlacements.offsetOrePlacement(20, true, 40, 10));

        register(context, NETHER_COPPER_ORE_PLACED, configuredFeatures.getOrThrow(ModConfiguredFeatures.NETHER_COPPER_ORE_KEY),
                ModOrePlacements.offsetOrePlacement(12, false, 40, 10));

        register(context, NETHER_DIAMOND_ORE_PLACED, configuredFeatures.getOrThrow(ModConfiguredFeatures.NETHER_DIAMOND_ORE_KEY),
                ModOrePlacements.offsetOrePlacement(6,true,40,10));

        register(context, NETHER_EMERALD_ORE_PLACED, configuredFeatures.getOrThrow(ModConfiguredFeatures.NETHER_EMERALD_ORE_KEY),
                ModOrePlacements.offsetOrePlacement(6, true,148, 252));

        register(context, NETHER_IRON_ORE_PLACED, configuredFeatures.getOrThrow(ModConfiguredFeatures.NETHER_IRON_ORE_KEY),
                ModOrePlacements.offsetOrePlacement(8, false, 40, 56));

        register(context, NETHER_LAPIS_ORE_PLACED, configuredFeatures.getOrThrow(ModConfiguredFeatures.NETHER_LAPIS_ORE_KEY),
                ModOrePlacements.offsetOrePlacement(10, false, 40, 56));

        register(context, NETHER_REDSTONE_ORE_PLACED, configuredFeatures.getOrThrow(ModConfiguredFeatures.NETHER_REDSTONE_ORE_KEY),
                ModOrePlacements.offsetOrePlacement(10, false, 40, 56));
    }


    private static ResourceKey<PlacedFeature> registerKey(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, Identifier.fromNamespaceAndPath(lqdfxsextras.MODID, name));
    }

    private static void register(BootstrapContext<PlacedFeature> context, ResourceKey<PlacedFeature> key, Holder<ConfiguredFeature<?, ?>> configuration,
                                 List<PlacementModifier> modifiers) {
        context.register(key, new PlacedFeature(configuration, List.copyOf(modifiers)));
    }
}