package work.lqdfxnet.extras.tweaks.dispenser;

import net.blay09.mods.balm.core.BalmRegistrar;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.SaplingBlock;
import org.jspecify.annotations.Nullable;
import work.lqdfxnet.extras.item.buckets.VillagerBucketDispenserBehavior;
import work.lqdfxnet.extras.Lqdfxsextras;

import java.util.List;
import java.util.Set;

/**
 * <p>26.4 dispensers are data driven: each item has a DISPENSE_BEHAVIOR component that points at a list in
 * data/&lt;namespace&gt;/dispense_behavior/. The list is tried top to bottom until one entry handles the item.</p>
 *
 * <p>This class registers our custom behavior types and points vanilla items at our lists.</p>
 */
public class ModDispenseBehaviors {

    public static void initialize(BalmRegistrar.Scoped<MapCodec<? extends DispenseBehavior>> types) {
        types.register("cauldron_drain", id -> CauldronDispenserBehavior.Drain.MAP_CODEC);
        types.register("cauldron_fill", id -> CauldronDispenserBehavior.Fill.MAP_CODEC);
        types.register("villager_scoop", id -> VillagerBucketDispenserBehavior.Scoop.MAP_CODEC);
        types.register("villager_release", id -> VillagerBucketDispenserBehavior.Release.MAP_CODEC);
    }

    public static final ResourceKey<List<DispenseBehavior>> EMPTY_BUCKET = key("empty_bucket");
    public static final ResourceKey<List<DispenseBehavior>> FILLED_BUCKET = key("filled_bucket");
    public static final ResourceKey<List<DispenseBehavior>> VILLAGER_BUCKET = key("villager_bucket");
    public static final ResourceKey<List<DispenseBehavior>> AXE = key("axe");
    public static final ResourceKey<List<DispenseBehavior>> SAPLING = key("sapling");

    private static ResourceKey<List<DispenseBehavior>> key(String name) {
        return ResourceKey.create(Registries.DISPENSE_BEHAVIOR, Lqdfxsextras.id(name));
    }

    /** The list a vanilla (or modded sapling) item should use, or null to leave the item as it is. */
    public static @Nullable ResourceKey<List<DispenseBehavior>> listFor(Item item) {
        if (item == Items.BUCKET) return EMPTY_BUCKET;
        if (item == Items.WATER_BUCKET || item == Items.LAVA_BUCKET || item == Items.POWDER_SNOW_BUCKET) return FILLED_BUCKET;
        if (AXES.contains(item)) return AXE;
        // Matched by block class, so modded saplings that extend SaplingBlock are picked up too
        if (item instanceof BlockItem blockItem && blockItem.getBlock() instanceof SaplingBlock) return SAPLING;
        return null;
    }

    private static final Set<Item> AXES = Set.of(Items.WOODEN_AXE, Items.STONE_AXE, Items.COPPER_AXE, Items.IRON_AXE,
            Items.GOLDEN_AXE, Items.DIAMOND_AXE, Items.NETHERITE_AXE);
}
