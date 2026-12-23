package work.lqdfxnet.extras.item;

import work.lqdfxnet.extras.tweaks.dispenser.ModDispenseBehaviors;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import work.lqdfxnet.extras.item.buckets.VillagerBucketItem;
import work.lqdfxnet.extras.item.chisel.ChiselItem;
import work.lqdfxnet.extras.item.trowel.TrowelItem;

import java.util.Map;

public class ModItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("lqdfxsextras");

    // Dust Items
    public static final DeferredItem<Item> COPPER_DUST = ITEMS.registerSimpleItem(
            "copper_dust",
            properties -> properties.stacksTo(64));

    public static final DeferredItem<Item> DIAMOND_DUST = ITEMS.registerSimpleItem(
            "diamond_dust",
            properties -> properties.stacksTo(64));

    public static final DeferredItem<Item> EMERALD_DUST = ITEMS.registerSimpleItem(
            "emerald_dust",
            properties -> properties.stacksTo(64));

    public static final DeferredItem<Item> GOLD_DUST = ITEMS.registerSimpleItem(
            "gold_dust",
            properties -> properties.stacksTo(64));

    public static final DeferredItem<Item> IRON_DUST = ITEMS.registerSimpleItem(
            "iron_dust",
            properties -> properties.stacksTo(64));

    public static final DeferredItem<Item> LAPIS_LAZULI_DUST = ITEMS.registerSimpleItem(
            "lapis_lazuli_dust",
            properties -> properties.stacksTo(64));

    public static final DeferredItem<Item> QUARTZ_DUST = ITEMS.registerSimpleItem(
            "quartz_dust",
            properties -> properties.stacksTo(64));


    // Villager Bucket Items
    // Filled variants — custom class since these need placement (useOn) behavior later, stack size 1
    public static final DeferredItem<Item> VILLAGER_BUCKET_PLAINS = ITEMS.registerItem(
            "villager_bucket_plains", VillagerBucketItem::new, props -> props.stacksTo(1).dispensed(ModDispenseBehaviors.VILLAGER_BUCKET));
    public static final DeferredItem<Item> VILLAGER_BUCKET_DESERT = ITEMS.registerItem(
            "villager_bucket_desert", VillagerBucketItem::new, props -> props.stacksTo(1).dispensed(ModDispenseBehaviors.VILLAGER_BUCKET));
    public static final DeferredItem<Item> VILLAGER_BUCKET_SAVANNA = ITEMS.registerItem(
            "villager_bucket_savanna", VillagerBucketItem::new, props -> props.stacksTo(1).dispensed(ModDispenseBehaviors.VILLAGER_BUCKET));
    public static final DeferredItem<Item> VILLAGER_BUCKET_TAIGA = ITEMS.registerItem(
            "villager_bucket_taiga", VillagerBucketItem::new, props -> props.stacksTo(1).dispensed(ModDispenseBehaviors.VILLAGER_BUCKET));
    public static final DeferredItem<Item> VILLAGER_BUCKET_SNOW = ITEMS.registerItem(
            "villager_bucket_snow", VillagerBucketItem::new, props -> props.stacksTo(1).dispensed(ModDispenseBehaviors.VILLAGER_BUCKET));
    public static final DeferredItem<Item> VILLAGER_BUCKET_SWAMP = ITEMS.registerItem(
            "villager_bucket_swamp", VillagerBucketItem::new, props -> props.stacksTo(1).dispensed(ModDispenseBehaviors.VILLAGER_BUCKET));
    public static final DeferredItem<Item> VILLAGER_BUCKET_JUNGLE = ITEMS.registerItem(
            "villager_bucket_jungle", VillagerBucketItem::new, props -> props.stacksTo(1).dispensed(ModDispenseBehaviors.VILLAGER_BUCKET));

    // Vanilla VillagerType registry keys are all in the "minecraft" namespace
    public static final Map<Identifier, DeferredItem<Item>> VILLAGER_BUCKET_BY_TYPE = Map.of(
            Identifier.withDefaultNamespace("plains"), VILLAGER_BUCKET_PLAINS,
            Identifier.withDefaultNamespace("desert"), VILLAGER_BUCKET_DESERT,
            Identifier.withDefaultNamespace("savanna"), VILLAGER_BUCKET_SAVANNA,
            Identifier.withDefaultNamespace("taiga"), VILLAGER_BUCKET_TAIGA,
            Identifier.withDefaultNamespace("snow"), VILLAGER_BUCKET_SNOW,
            Identifier.withDefaultNamespace("swamp"), VILLAGER_BUCKET_SWAMP,
            Identifier.withDefaultNamespace("jungle"), VILLAGER_BUCKET_JUNGLE
    );

    public static final DeferredItem<Item> WITHER_SKELETON_FRAGMENTED_SKULL = ITEMS.registerSimpleItem(
            "wither_skeleton_fragmented_skull",
            properties -> properties.stacksTo(64));

    public static final DeferredItem<Item> TROWEL_ITEM = ITEMS.registerItem(
            "iron_trowel",
            TrowelItem::new, props -> props.durability(256).stacksTo(1));

    public static final DeferredItem<Item> CHISEL_ITEM = ITEMS.registerItem(
            "iron_chisel",
            ChiselItem::new, props -> props.durability(256).stacksTo(1));


    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
