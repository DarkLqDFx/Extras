package work.lqdfxnet.extras.item;

import net.blay09.mods.balm.world.item.BalmItemRegistrar;
import net.blay09.mods.balm.world.item.DeferredItem;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import work.lqdfxnet.extras.item.areatool.AreaToolMaterials;
import work.lqdfxnet.extras.item.buckets.VillagerBucketItem;
import work.lqdfxnet.extras.item.buckets.VillagerBucketMob;
import work.lqdfxnet.extras.item.chisel.ChiselItem;
import work.lqdfxnet.extras.item.excavator.ExcavatorItem;
import work.lqdfxnet.extras.item.magnet.MagnetItem;
import work.lqdfxnet.extras.item.magnet.MagnetTier;
import work.lqdfxnet.extras.item.sledgehammer.SledgeHammerItem;
import work.lqdfxnet.extras.item.trowel.TrowelItem;
import work.lqdfxnet.extras.tweaks.dispenser.ModDispenseBehaviors;

import java.util.HashMap;
import java.util.Map;

public class ModItems {

    public static DeferredItem COPPER_DUST;
    public static DeferredItem DIAMOND_DUST;
    public static DeferredItem EMERALD_DUST;
    public static DeferredItem GOLD_DUST;
    public static DeferredItem IRON_DUST;
    public static DeferredItem LAPIS_LAZULI_DUST;
    public static DeferredItem QUARTZ_DUST;
    public static DeferredItem VILLAGER_BUCKET_PLAINS;
    public static DeferredItem VILLAGER_BUCKET_DESERT;
    public static DeferredItem VILLAGER_BUCKET_SAVANNA;
    public static DeferredItem VILLAGER_BUCKET_TAIGA;
    public static DeferredItem VILLAGER_BUCKET_SNOW;
    public static DeferredItem VILLAGER_BUCKET_SWAMP;
    public static DeferredItem VILLAGER_BUCKET_JUNGLE;
    public static DeferredItem VILLAGER_BUCKET_ZOMBIE;
    public static DeferredItem VILLAGER_BUCKET_WANDERING_TRADER;
    public static DeferredItem WITHER_SKELETON_FRAGMENTED_SKULL;
    public static DeferredItem TROWEL_ITEM;
    public static DeferredItem CHISEL_ITEM;
    public static DeferredItem MAGNET_TIER_1;
    public static DeferredItem MAGNET_TIER_2;
    public static DeferredItem MAGNET_TIER_3;
    public static DeferredItem SLEDGE_HAMMER_IRON;
    public static DeferredItem SLEDGE_HAMMER_DIAMOND;
    public static DeferredItem SLEDGE_HAMMER_NETHERITE;
    public static DeferredItem EXCAVATOR_IRON;
    public static DeferredItem EXCAVATOR_DIAMOND;
    public static DeferredItem EXCAVATOR_NETHERITE;

    // Villager type id -> filled bucket. Filled in initialize
    public static final Map<Identifier, DeferredItem> VILLAGER_BUCKET_BY_TYPE = new HashMap<>();

    public static void initialize(BalmItemRegistrar items) {
        // Dust Items
        COPPER_DUST = items.register("copper_dust", Item::new, properties -> properties.stacksTo(64)).asDeferredItem();

        DIAMOND_DUST = items.register("diamond_dust", Item::new, properties -> properties.stacksTo(64)).asDeferredItem();

        EMERALD_DUST = items.register("emerald_dust", Item::new, properties -> properties.stacksTo(64)).asDeferredItem();

        GOLD_DUST = items.register("gold_dust", Item::new, properties -> properties.stacksTo(64)).asDeferredItem();

        IRON_DUST = items.register("iron_dust", Item::new, properties -> properties.stacksTo(64)).asDeferredItem();

        LAPIS_LAZULI_DUST = items.register("lapis_lazuli_dust", Item::new, properties -> properties.stacksTo(64)).asDeferredItem();

        QUARTZ_DUST = items.register("quartz_dust", Item::new, properties -> properties.stacksTo(64)).asDeferredItem();

        // Villager Bucket Items
        // Filled variants — custom class since these need placement (useOn) behavior later, stack size 1
        VILLAGER_BUCKET_PLAINS = items.register("villager_bucket_plains", props -> new VillagerBucketItem(VillagerBucketMob.VILLAGER, props), props -> props.stacksTo(1).dispensed(ModDispenseBehaviors.VILLAGER_BUCKET)).asDeferredItem();
        VILLAGER_BUCKET_DESERT = items.register("villager_bucket_desert", props -> new VillagerBucketItem(VillagerBucketMob.VILLAGER, props), props -> props.stacksTo(1).dispensed(ModDispenseBehaviors.VILLAGER_BUCKET)).asDeferredItem();
        VILLAGER_BUCKET_SAVANNA = items.register("villager_bucket_savanna", props -> new VillagerBucketItem(VillagerBucketMob.VILLAGER, props), props -> props.stacksTo(1).dispensed(ModDispenseBehaviors.VILLAGER_BUCKET)).asDeferredItem();
        VILLAGER_BUCKET_TAIGA = items.register("villager_bucket_taiga", props -> new VillagerBucketItem(VillagerBucketMob.VILLAGER, props), props -> props.stacksTo(1).dispensed(ModDispenseBehaviors.VILLAGER_BUCKET)).asDeferredItem();
        VILLAGER_BUCKET_SNOW = items.register("villager_bucket_snow", props -> new VillagerBucketItem(VillagerBucketMob.VILLAGER, props), props -> props.stacksTo(1).dispensed(ModDispenseBehaviors.VILLAGER_BUCKET)).asDeferredItem();
        VILLAGER_BUCKET_SWAMP = items.register("villager_bucket_swamp", props -> new VillagerBucketItem(VillagerBucketMob.VILLAGER, props), props -> props.stacksTo(1).dispensed(ModDispenseBehaviors.VILLAGER_BUCKET)).asDeferredItem();
        VILLAGER_BUCKET_JUNGLE = items.register("villager_bucket_jungle", props -> new VillagerBucketItem(VillagerBucketMob.VILLAGER, props), props -> props.stacksTo(1).dispensed(ModDispenseBehaviors.VILLAGER_BUCKET)).asDeferredItem();
        VILLAGER_BUCKET_ZOMBIE = items.register("villager_bucket_zombie", props -> new VillagerBucketItem(VillagerBucketMob.ZOMBIE_VILLAGER, props), props -> props.stacksTo(1).dispensed(ModDispenseBehaviors.VILLAGER_BUCKET)).asDeferredItem();
        VILLAGER_BUCKET_WANDERING_TRADER = items.register("villager_bucket_wandering_trader", props -> new VillagerBucketItem(VillagerBucketMob.WANDERING_TRADER, props), props -> props.stacksTo(1).dispensed(ModDispenseBehaviors.VILLAGER_BUCKET)).asDeferredItem();

        // Vanilla VillagerType registry keys are all in the "minecraft" namespace
        VILLAGER_BUCKET_BY_TYPE.put(Identifier.withDefaultNamespace("plains"), VILLAGER_BUCKET_PLAINS);
        VILLAGER_BUCKET_BY_TYPE.put(Identifier.withDefaultNamespace("desert"), VILLAGER_BUCKET_DESERT);
        VILLAGER_BUCKET_BY_TYPE.put(Identifier.withDefaultNamespace("savanna"), VILLAGER_BUCKET_SAVANNA);
        VILLAGER_BUCKET_BY_TYPE.put(Identifier.withDefaultNamespace("taiga"), VILLAGER_BUCKET_TAIGA);
        VILLAGER_BUCKET_BY_TYPE.put(Identifier.withDefaultNamespace("snow"), VILLAGER_BUCKET_SNOW);
        VILLAGER_BUCKET_BY_TYPE.put(Identifier.withDefaultNamespace("swamp"), VILLAGER_BUCKET_SWAMP);
        VILLAGER_BUCKET_BY_TYPE.put(Identifier.withDefaultNamespace("jungle"), VILLAGER_BUCKET_JUNGLE);

        WITHER_SKELETON_FRAGMENTED_SKULL = items.register("wither_skeleton_fragmented_skull", Item::new, properties -> properties.stacksTo(64)).asDeferredItem();

        TROWEL_ITEM = items.register("iron_trowel", TrowelItem::new, props -> props.durability(256).stacksTo(1)).asDeferredItem();

        CHISEL_ITEM = items.register("iron_chisel", ChiselItem::new, props -> props.durability(256).stacksTo(1)).asDeferredItem();

        MAGNET_TIER_1 = items.register("magnet_tier_1", props -> new MagnetItem(MagnetTier.TIER_1, props), props -> props.stacksTo(1)).asDeferredItem();
        MAGNET_TIER_2 = items.register("magnet_tier_2", props -> new MagnetItem(MagnetTier.TIER_2, props), props -> props.stacksTo(1)).asDeferredItem();
        MAGNET_TIER_3 = items.register("magnet_tier_3", props -> new MagnetItem(MagnetTier.TIER_3, props), props -> props.stacksTo(1)).asDeferredItem();

        // 3x3 mining tools. Their stats are in AreaToolMaterials
        SLEDGE_HAMMER_IRON = items.register("sledge_hammer_iron", SledgeHammerItem::new, props -> SledgeHammerItem.stats(props, AreaToolMaterials.IRON)).asDeferredItem();
        SLEDGE_HAMMER_DIAMOND = items.register("sledge_hammer_diamond", SledgeHammerItem::new, props -> SledgeHammerItem.stats(props, AreaToolMaterials.DIAMOND)).asDeferredItem();
        SLEDGE_HAMMER_NETHERITE = items.register("sledge_hammer_netherite", SledgeHammerItem::new, props -> SledgeHammerItem.stats(props, AreaToolMaterials.NETHERITE).fireResistant()).asDeferredItem();
        EXCAVATOR_IRON = items.register("excavator_iron", ExcavatorItem::new, props -> ExcavatorItem.stats(props, AreaToolMaterials.IRON)).asDeferredItem();
        EXCAVATOR_DIAMOND = items.register("excavator_diamond", ExcavatorItem::new, props -> ExcavatorItem.stats(props, AreaToolMaterials.DIAMOND)).asDeferredItem();
        EXCAVATOR_NETHERITE = items.register("excavator_netherite", ExcavatorItem::new, props -> ExcavatorItem.stats(props, AreaToolMaterials.NETHERITE).fireResistant()).asDeferredItem();
    }
}
