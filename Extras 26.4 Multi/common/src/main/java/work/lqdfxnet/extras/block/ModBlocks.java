package work.lqdfxnet.extras.block;

import net.blay09.mods.balm.world.level.block.BalmBlockRegistrar;
import net.blay09.mods.balm.world.level.block.DeferredBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import work.lqdfxnet.extras.block.sawmill.SawmillBlock;
import work.lqdfxnet.extras.block.sleepingbag.SleepingBag;
import work.lqdfxnet.extras.block.stonecrusher.StoneCrusherBlock;
import work.lqdfxnet.extras.block.duct.DuctBlock;
import work.lqdfxnet.extras.block.filteredhopper.FilteredHopperBlock;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

public class ModBlocks {

    public static DeferredBlock DUCT_BLOCK;
    public static DeferredBlock FILTERED_HOPPER;
    public static DeferredBlock STONE_CRUSHER_BLOCK;
    public static DeferredBlock SAWMILL;
    public static DeferredBlock GRASS_CARPET;
    public static DeferredBlock GRANITE_QUARTZ_ORE;
    public static DeferredBlock DEEPSLATE_QUARTZ_ORE;
    public static DeferredBlock NETHER_COAL_ORE;
    public static DeferredBlock NETHER_COPPER_ORE;
    public static DeferredBlock NETHER_DIAMOND_ORE;
    public static DeferredBlock NETHER_EMERALD_ORE;
    public static DeferredBlock NETHER_IRON_ORE;
    public static DeferredBlock NETHER_LAPIS_ORE;
    public static DeferredBlock NETHER_REDSTONE_ORE;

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

        // Nether Ore Blocks - XP matches the vanilla overworld ore

        GRANITE_QUARTZ_ORE = registerBlock(blocks,
                "granite_quartz_ore",
                properties -> new DropExperienceBlock(UniformInt.of(3, 7),properties
                        .mapColor(MapColor.QUARTZ)
                        .instrument(NoteBlockInstrument.BASEDRUM)
                        .requiresCorrectToolForDrops()
                        .strength(3.0F, 3.0F)
                        .sound(BlockSoundSets.NETHER_ORE)
                ));

        DEEPSLATE_QUARTZ_ORE = registerBlock(blocks,
                "deepslate_quartz_ore",
                properties -> new DropExperienceBlock(UniformInt.of(3, 7),properties
                        .mapColor(MapColor.NETHER)
                        .instrument(NoteBlockInstrument.BASEDRUM)
                        .requiresCorrectToolForDrops()
                        .strength(3.0F, 3.0F)
                        .sound(BlockSoundSets.NETHER_ORE)
                ));


        NETHER_COAL_ORE = netherOre(blocks, "nether_coal_ore", UniformInt.of(0, 2));
        NETHER_COPPER_ORE = netherOre(blocks, "nether_copper_ore", ConstantInt.ZERO);
        NETHER_DIAMOND_ORE = netherOre(blocks, "nether_diamond_ore", UniformInt.of(3, 7));
        NETHER_EMERALD_ORE = netherOre(blocks, "nether_emerald_ore", UniformInt.of(3, 7));
        NETHER_IRON_ORE = netherOre(blocks, "nether_iron_ore", ConstantInt.ZERO);
        NETHER_LAPIS_ORE = netherOre(blocks, "nether_lapis_ore", UniformInt.of(2, 5));

        // Real redstone ore block: gets the LIT property, glows when touched, drops 1-5 XP like vanilla
        NETHER_REDSTONE_ORE = registerBlock(blocks,
                "nether_redstone_ore",
                properties -> new RedStoneOreBlock(UniformInt.of(1, 5), netherOreProperties(properties)
                        .randomTicks()
                        .lightLevel(state -> state.getValue(BlockStateProperties.LIT) ? 9 : 0)));
    }

    private static DeferredBlock netherOre(BalmBlockRegistrar blocks, String name, IntProvider xp) {
        return registerBlock(blocks, name, properties -> new DropExperienceBlock(xp, netherOreProperties(properties)));
    }

    // Same values vanilla uses for nether quartz / nether gold ore
    private static BlockBehaviour.Properties netherOreProperties(BlockBehaviour.Properties properties) {
        return properties
                .mapColor(MapColor.NETHER)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .strength(3.0F, 3.0F)
                .sound(BlockSoundSets.NETHER_ORE);
    }

    // Registers the block together with its item
    private static DeferredBlock registerBlock(BalmBlockRegistrar blocks, String name, Function<BlockBehaviour.Properties, Block> constructor) {
        return blocks.register(name, constructor, properties -> properties).withDefaultItem().asDeferredBlock();
    }
}
