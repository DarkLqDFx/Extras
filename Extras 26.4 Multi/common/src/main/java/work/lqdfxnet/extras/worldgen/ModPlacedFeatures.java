package work.lqdfxnet.extras.worldgen;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import work.lqdfxnet.extras.Lqdfxsextras;

import java.util.List;

public class ModPlacedFeatures {
    /* Overworld Ores */
    public static final ResourceKey<PlacedFeature> GRANITE_QUARTZ_ORE_PLACED = registerKey("granite_quartz_ore_placed");
    public static final ResourceKey<PlacedFeature> DEEPSLATE_QUARTZ_ORE_PLACED = registerKey("deepslate_quartz_ore_placed");

    /* Nether Ores */
    // Nothing added yet

    /* End Ores */
    // Nothing added yet

    public static void bootstrap(BootstrapContext<PlacedFeature> context) {
        // 26.3: Registries.CONFIGURED_FEATURE -> Registries.FEATURE
        var configuredFeatures = context.lookup(Registries.FEATURE);
        // count = attempts per chunk
        register(context, GRANITE_QUARTZ_ORE_PLACED, configuredFeatures.getOrThrow(ModConfiguredFeatures.GRANITE_QUARTZ_ORE_KEY),
                ModOrePlacements.absoluteOrePlacement(20, true, 0, 128));

        register(context, DEEPSLATE_QUARTZ_ORE_PLACED, configuredFeatures.getOrThrow(ModConfiguredFeatures.DEEPSLATE_QUARTZ_ORE_KEY),
                ModOrePlacements.absoluteOrePlacement(6, true, -64, 0));
    }


    private static ResourceKey<PlacedFeature> registerKey(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, Lqdfxsextras.id(name));
    }

    private static void register(BootstrapContext<PlacedFeature> context, ResourceKey<PlacedFeature> key, Holder<Feature> configuration,
                                 List<PlacementModifier> modifiers) {
        context.register(key, new PlacedFeature(configuration, List.copyOf(modifiers)));
    }
}
