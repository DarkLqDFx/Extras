package work.lqdfxnet.extras.block;

import net.blay09.mods.balm.world.level.block.BalmBlockRegistrar;
import net.blay09.mods.balm.world.level.block.DeferredBlock;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import work.lqdfxnet.extras.block.sawmill.SawmillBlock;
import work.lqdfxnet.extras.block.sleepingbag.SleepingBag;
import work.lqdfxnet.extras.block.stonecrusher.StoneCrusherBlock;
import work.lqdfxnet.extras.block.backpack.BackpackBlock;
import work.lqdfxnet.extras.block.backpack.EnderPackBlock;
import work.lqdfxnet.extras.block.duct.DuctBlock;
import work.lqdfxnet.extras.block.filteredhopper.FilteredHopperBlock;
import work.lqdfxnet.extras.item.backpack.BackpackItem;
import work.lqdfxnet.extras.item.backpack.BackpackType;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

public class ModBlocks {

    public static DeferredBlock DUCT_BLOCK;
    public static DeferredBlock FILTERED_HOPPER;
    public static DeferredBlock STONE_CRUSHER_BLOCK;
    public static DeferredBlock SAWMILL;
    public static DeferredBlock GRASS_CARPET;
    public static DeferredBlock BACKPACK;
    public static DeferredBlock UPGRADED_BACKPACK;
    public static DeferredBlock ENDER_PACK;
    public static DeferredBlock GRANITE_QUARTZ_ORE;
    public static DeferredBlock DEEPSLATE_QUARTZ_ORE;

    // Sleeping bags: one block per dye colour, ids are <colour>_sleeping_bag (EnumMap keeps vanilla dye order)
    public static final Map<DyeColor, DeferredBlock> SLEEPING_BAGS = new EnumMap<>(DyeColor.class);

    public static void initialize(BalmBlockRegistrar blocks) {
        DUCT_BLOCK = registerBlock(blocks,
                "duct_block",
                properties ->  new DuctBlock(properties
                        .mapColor(MapColor.STONE)
                        .requiresCorrectToolForDrops()
                        .strength(3.0F, 4.8F)
                        .sound(BlockSoundSets.STONE)
                        .noOcclusion()
                ));

        // Filtered Hopper: one-item filter that pulls from an inventory above and pushes
        FILTERED_HOPPER = registerBlock(blocks,
                "filtered_hopper",
                properties -> new FilteredHopperBlock(properties
                        .mapColor(MapColor.STONE)
                        .requiresCorrectToolForDrops()
                        .strength(3.0F, 4.8F)
                        .sound(BlockSoundSets.STONE)
                        .noOcclusion()
                ));

        STONE_CRUSHER_BLOCK = registerBlock(blocks,
                "stone_crusher_block",
                properties ->  new StoneCrusherBlock(properties
                        .mapColor(MapColor.STONE)
                        .requiresCorrectToolForDrops()
                        .strength(3.0F, 4.8F)
                        .sound(BlockSoundSets.STONE)
                        .noOcclusion()
                ));

        // Sawmill: a stonecutter for wood. Wood sound/strength, mined with an axe
        SAWMILL = registerBlock(blocks,
                "sawmill",
                properties -> new SawmillBlock(properties
                        .mapColor(MapColor.WOOD)
                        .strength(2.5F)
                        .sound(BlockSoundSets.WOOD)
                        .noOcclusion()
                ));

        GRASS_CARPET = registerBlock(blocks,
                "grass_carpet",
                properties -> new CarpetBlock(properties)
        );

        for (DyeColor color : DyeColor.values()) {
            SLEEPING_BAGS.put(color, blocks.register(
                    color.getName() + "_sleeping_bag",
                    properties -> new SleepingBag(color, properties
                            .mapColor(state -> state.getValue(SleepingBag.PART) == BedPart.FOOT ? MapColor.DYE_TO_DEFAULT_COLOR.pick(color) : MapColor.WOOL)
                            .sound(BlockSoundSets.WOOL)
                            .strength(0.2F)
                            .noOcclusion()
                            .ignitedByLava()
                            .pushReaction(PushReaction.POPPED)),
                    properties -> properties
            ).withDefaultItem(itemProps -> itemProps.stacksTo(1)).asDeferredBlock());
        }

        // Backpack: 27 slots that stay inside when it's picked up. The dye colour is stored on it, so one block covers them all
        BACKPACK = registerBackpack(blocks, "backpack", BackpackType.BASIC);
        // The same with a 4th row for shulker boxes and tools
        UPGRADED_BACKPACK = registerBackpack(blocks, "upgraded_backpack", BackpackType.UPGRADED);

        // Ender Pack: opens the player's ender chest. Glows like one when placed
        ENDER_PACK = blocks.register(
                "ender_pack",
                properties -> new EnderPackBlock(properties
                        .mapColor(MapColor.STONE)
                        .strength(0.8F)
                        .sound(BlockSoundSets.WOOL)
                        .lightLevel(state -> 7)
                        .forceSolidOn()
                        .noOcclusion()
                        .pushReaction(PushReaction.POPPED)),
                properties -> properties
        ).withItem(BackpackItem::new, itemProps -> itemProps.stacksTo(1)
                .component(DataComponents.EQUIPPABLE, BackpackItem.WORN_ON_BACK)
                .dispensed(DispenseBehaviorIds.EQUIPMENT)).asDeferredBlock();

        // Overworld quartz ores - XP matches vanilla Nether quartz ore

        GRANITE_QUARTZ_ORE = registerBlock(blocks,
                "granite_quartz_ore",
                properties -> new DropExperienceBlock(UniformInt.of(2, 5),properties
                        .mapColor(MapColor.QUARTZ)
                        .instrument(NoteBlockInstrument.BASEDRUM)
                        .requiresCorrectToolForDrops()
                        .strength(3.0F, 3.0F)
                        .sound(BlockSoundSets.NETHER_ORE)
                ));

        DEEPSLATE_QUARTZ_ORE = registerBlock(blocks,
                "deepslate_quartz_ore",
                properties -> new DropExperienceBlock(UniformInt.of(2, 5),properties
                        .mapColor(MapColor.NETHER)
                        .instrument(NoteBlockInstrument.BASEDRUM)
                        .requiresCorrectToolForDrops()
                        .strength(3.0F, 3.0F)
                        .sound(BlockSoundSets.NETHER_ORE)
                ));
    }

    // Registers the block together with its item
    private static DeferredBlock registerBackpack(BalmBlockRegistrar blocks, String name, BackpackType type) {
        return blocks.register(
                name,
                properties -> new BackpackBlock(type, properties
                        .mapColor(MapColor.WOOL)
                        .strength(0.8F)
                        .sound(BlockSoundSets.WOOL)
                        .forceSolidOn()
                        .noOcclusion()
                        .pushReaction(PushReaction.POPPED)),
                properties -> properties
        ).withItem(BackpackItem::new, itemProps -> itemProps.stacksTo(1)
                .component(DataComponents.CONTAINER, ItemContainerContents.EMPTY)
                .component(DataComponents.EQUIPPABLE, BackpackItem.WORN_ON_BACK)
                .dispensed(DispenseBehaviorIds.EQUIPMENT)).asDeferredBlock();
    }

    private static DeferredBlock registerBlock(BalmBlockRegistrar blocks, String name, Function<BlockBehaviour.Properties, Block> constructor) {
        return blocks.register(name, constructor, properties -> properties).withDefaultItem().asDeferredBlock();
    }
}
