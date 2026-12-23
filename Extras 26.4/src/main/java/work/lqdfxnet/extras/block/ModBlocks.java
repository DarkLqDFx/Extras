package work.lqdfxnet.extras.block;

import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import work.lqdfxnet.extras.block.sawmill.SawmillBlock;
import work.lqdfxnet.extras.block.sleepingbag.SleepingBag;
import work.lqdfxnet.extras.block.stonecrusher.StoneCrusherBlock;
import work.lqdfxnet.extras.lqdfxsextras;
import work.lqdfxnet.extras.item.ModItems;
import work.lqdfxnet.extras.block.duct.DuctBlock;
import work.lqdfxnet.extras.block.filteredhopper.FilteredHopperBlock;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.UnaryOperator;

public class ModBlocks {

    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(lqdfxsextras.MODID);

    public static final DeferredBlock<Block> DUCT_BLOCK = registerBlock(
            "duct_block",
            properties ->  new DuctBlock(properties
                    .mapColor(MapColor.STONE)
                    .requiresCorrectToolForDrops()
                    .strength(3.0F, 4.8F)
                    .sound(BlockSoundSets.STONE)
                    .noOcclusion()
            ));

    // Filtered Hopper: one-item filter that pulls from an inventory above and pushes
    public static final DeferredBlock<Block> FILTERED_HOPPER = registerBlock(
            "filtered_hopper",
            properties -> new FilteredHopperBlock(properties
                    .mapColor(MapColor.STONE)
                    .requiresCorrectToolForDrops()
                    .strength(3.0F, 4.8F)
                    .sound(BlockSoundSets.STONE)
                    .noOcclusion()
            ));

    public static final DeferredBlock<Block> STONE_CRUSHER_BLOCK = registerBlock(
            "stone_crusher_block",
            properties ->  new StoneCrusherBlock(properties
                    .mapColor(MapColor.STONE)
                    .requiresCorrectToolForDrops()
                    .strength(3.0F, 4.8F)
                    .sound(BlockSoundSets.STONE)
                    .noOcclusion()
            ));

    // Sawmill: a stonecutter for wood. Wood sound/strength, mined with an axe
    public static final DeferredBlock<Block> SAWMILL = registerBlock(
            "sawmill",
            properties -> new SawmillBlock(properties
                    .mapColor(MapColor.WOOD)
                    .strength(2.5F)
                    .sound(BlockSoundSets.WOOD)
                    .noOcclusion()
            ));

    public static final DeferredBlock<Block> GRASS_CARPET = registerBlock(
            "grass_carpet",
            properties -> new CarpetBlock(properties)
    );

    // Sleeping bags: one block per dye colour, ids are <colour>_sleeping_bag (EnumMap keeps vanilla dye order)
    public static final Map<DyeColor, DeferredBlock<SleepingBag>> SLEEPING_BAGS = registerSleepingBags();

    private static Map<DyeColor, DeferredBlock<SleepingBag>> registerSleepingBags() {
        Map<DyeColor, DeferredBlock<SleepingBag>> bags = new EnumMap<>(DyeColor.class);
        for (DyeColor color : DyeColor.values()) {
            bags.put(color, registerBlock(
                    color.getName() + "_sleeping_bag",
                    properties -> new SleepingBag(color, properties
                            .mapColor(state -> state.getValue(SleepingBag.PART) == BedPart.FOOT ? MapColor.DYE_TO_DEFAULT_COLOR.pick(color) : MapColor.WOOL)
                            .sound(BlockSoundSets.WOOL)
                            .strength(0.2F)
                            .noOcclusion()
                            .ignitedByLava()
                            .pushReaction(PushReaction.POPPED)),
                            itemsProps -> itemsProps.stacksTo(1)
            ));
        }
        return bags;
    }

    // Nether Ore Blocks - XP matches the vanilla overworld ore

    public static final DeferredBlock<Block> GRANITE_QUARTZ_ORE = registerBlock(
            "granite_quartz_ore",
            properties -> new DropExperienceBlock(UniformInt.of(3, 7),properties
                    .mapColor(MapColor.QUARTZ)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops()
                    .strength(3.0F, 3.0F)
                    .sound(BlockSoundSets.NETHER_ORE)
            ));

    public static final DeferredBlock<Block> DEEPSLATE_QUARTZ_ORE = registerBlock(
            "deepslate_quartz_ore",
            properties -> new DropExperienceBlock(UniformInt.of(3, 7),properties
                    .mapColor(MapColor.NETHER)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops()
                    .strength(3.0F, 3.0F)
                    .sound(BlockSoundSets.NETHER_ORE)
            ));


    public static final DeferredBlock<Block> NETHER_COAL_ORE     = netherOre("nether_coal_ore", UniformInt.of(0, 2));
    public static final DeferredBlock<Block> NETHER_COPPER_ORE   = netherOre("nether_copper_ore", ConstantInt.ZERO);
    public static final DeferredBlock<Block> NETHER_DIAMOND_ORE  = netherOre("nether_diamond_ore", UniformInt.of(3, 7));
    public static final DeferredBlock<Block> NETHER_EMERALD_ORE  = netherOre("nether_emerald_ore", UniformInt.of(3, 7));
    public static final DeferredBlock<Block> NETHER_IRON_ORE     = netherOre("nether_iron_ore", ConstantInt.ZERO);
    public static final DeferredBlock<Block> NETHER_LAPIS_ORE    = netherOre("nether_lapis_ore", UniformInt.of(2, 5));

    // Real redstone ore block: gets the LIT property, glows when touched, drops 1-5 XP like vanilla
    public static final DeferredBlock<Block> NETHER_REDSTONE_ORE = registerBlock(
            "nether_redstone_ore",
            properties -> new RedStoneOreBlock(UniformInt.of(1, 5), netherOreProperties(properties)
                    .randomTicks()
                    .lightLevel(state -> state.getValue(BlockStateProperties.LIT) ? 9 : 0)));

    private static DeferredBlock<Block> netherOre(String name, IntProvider xp) {
        return registerBlock(name, properties -> new DropExperienceBlock(xp, netherOreProperties(properties)));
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

    private static <T extends Block> DeferredBlock<T> registerBlock(String name, Function<BlockBehaviour.Properties, T> function) {
        DeferredBlock<T> toReturn = BLOCKS.registerBlock(name, function);
        registerBlockItem(name, toReturn);
        return toReturn;
    }

    private static <T extends Block> DeferredBlock<T> registerBlock(String name, Function<BlockBehaviour.Properties, T> function,
                                                                    UnaryOperator<Item.Properties> itemProperties) {
        DeferredBlock<T> toReturn = BLOCKS.registerBlock(name, function);
        ModItems.ITEMS.registerItem(name, properties -> new BlockItem(toReturn.get(), itemProperties.apply(properties).useBlockDescriptionPrefix()));
        return toReturn;
    }

    private static <T extends Block> void registerBlockItem(String name, DeferredBlock<T> block) {
        ModItems.ITEMS.registerItem(name, properties -> new BlockItem(block.get(), properties.useBlockDescriptionPrefix()));
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}