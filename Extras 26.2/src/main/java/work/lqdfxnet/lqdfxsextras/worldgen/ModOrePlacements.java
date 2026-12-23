package work.lqdfxnet.lqdfxsextras.worldgen;

import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.placement.*;

import java.util.List;

public class ModOrePlacements {
    public static List<PlacementModifier> orePlacement(PlacementModifier frequencyModifier, PlacementModifier heightRange) {
        return List.of(frequencyModifier, InSquarePlacement.spread(), heightRange, BiomeFilter.biome());
    }

    public static List<PlacementModifier> customOrePlacement(int attempts, PlacementModifier heightRange) {
        return orePlacement(CountPlacement.of(attempts), heightRange);
    }


    public static List<PlacementModifier> absoluteOrePlacement(int attempts, boolean uniform, int minHeight, int maxHeight) {
        HeightRangePlacement heightRange;
        if (uniform) {
            heightRange = HeightRangePlacement.uniform(VerticalAnchor.absolute(minHeight), VerticalAnchor.absolute(maxHeight));
        } else {
            heightRange = HeightRangePlacement.triangle(VerticalAnchor.absolute(minHeight), VerticalAnchor.absolute(minHeight));
        }
        return orePlacement(CountPlacement.of(attempts), heightRange);
    }

    public static List<PlacementModifier> offsetOrePlacement(int attempts, boolean uniform, int aboveBottom, int belowTop) {
        HeightRangePlacement heightRange;
        if (uniform) {
            heightRange = HeightRangePlacement.uniform(VerticalAnchor.aboveBottom(aboveBottom), VerticalAnchor.belowTop(belowTop));
        } else {
            heightRange = HeightRangePlacement.triangle(VerticalAnchor.aboveBottom(aboveBottom), VerticalAnchor.belowTop(belowTop));
        }

        return orePlacement(CountPlacement.of(attempts), heightRange);
    }

    public static List<PlacementModifier> rareCustomOrePlacement(int rarity, PlacementModifier heightRange) {
        return orePlacement(RarityFilter.onAverageOnceEvery(rarity), heightRange);
    }

}
