package work.lqdfxnet.extras.tweaks.dispenser;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.SaplingBlock;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import work.lqdfxnet.extras.item.buckets.VillagerBucketDispenserBehavior;
import work.lqdfxnet.extras.lqdfxsextras;

import java.util.List;

/**
 * <p>26.4 dispensers are data driven: each item has a DISPENSE_BEHAVIOR component that points at a list in
 * data/&lt;namespace&gt;/dispense_behavior/. The list is tried top to bottom until one entry handles the item.</p>
 *
 * <p>This class registers our custom behavior types and points vanilla items at our lists.</p>
 */
public class ModDispenseBehaviors {

    public static final DeferredRegister<MapCodec<? extends DispenseBehavior>> TYPES =
            DeferredRegister.create(Registries.DISPENSE_BEHAVIOR_TYPE, lqdfxsextras.MODID);

    static {
        TYPES.register("cauldron_drain", () -> CauldronDispenserBehavior.Drain.MAP_CODEC);
        TYPES.register("cauldron_fill", () -> CauldronDispenserBehavior.Fill.MAP_CODEC);
        TYPES.register("villager_scoop", () -> VillagerBucketDispenserBehavior.Scoop.MAP_CODEC);
        TYPES.register("villager_release", () -> VillagerBucketDispenserBehavior.Release.MAP_CODEC);
    }

    public static final ResourceKey<List<DispenseBehavior>> EMPTY_BUCKET = key("empty_bucket");
    public static final ResourceKey<List<DispenseBehavior>> FILLED_BUCKET = key("filled_bucket");
    public static final ResourceKey<List<DispenseBehavior>> VILLAGER_BUCKET = key("villager_bucket");
    public static final ResourceKey<List<DispenseBehavior>> AXE = key("axe");
    public static final ResourceKey<List<DispenseBehavior>> SAPLING = key("sapling");

    private static ResourceKey<List<DispenseBehavior>> key(String name) {
        return ResourceKey.create(Registries.DISPENSE_BEHAVIOR, Identifier.fromNamespaceAndPath(lqdfxsextras.MODID, name));
    }

    public static void register(IEventBus modEventBus) {
        TYPES.register(modEventBus);
        modEventBus.addListener(ModDispenseBehaviors::modifyDefaultComponents);
    }

    private static void modifyDefaultComponents(ModifyDefaultComponentsEvent event) {
        use(event, Items.BUCKET, EMPTY_BUCKET);
        use(event, Items.WATER_BUCKET, FILLED_BUCKET);
        use(event, Items.LAVA_BUCKET, FILLED_BUCKET);
        use(event, Items.POWDER_SNOW_BUCKET, FILLED_BUCKET);

        for (Item axe : List.of(Items.WOODEN_AXE, Items.STONE_AXE, Items.COPPER_AXE, Items.IRON_AXE,
                Items.GOLDEN_AXE, Items.DIAMOND_AXE, Items.NETHERITE_AXE)) {
            use(event, axe, AXE);
        }

        // Matched by block class, so modded saplings that extend SaplingBlock are picked up too
        event.modifyMatching(
                (item, components) -> item instanceof BlockItem blockItem && blockItem.getBlock() instanceof SaplingBlock,
                (builder, context, item) -> set(builder, context, SAPLING));
    }

    private static void use(ModifyDefaultComponentsEvent event, Item target, ResourceKey<List<DispenseBehavior>> list) {
        event.modify(target, (builder, context, item) -> set(builder, context, list));
    }

    private static void set(net.minecraft.core.component.DataComponentMap.Builder builder, HolderLookup.Provider context,
                            ResourceKey<List<DispenseBehavior>> list) {
        builder.set(DataComponents.DISPENSE_BEHAVIOR, context.getOrThrow(list));
    }
}
