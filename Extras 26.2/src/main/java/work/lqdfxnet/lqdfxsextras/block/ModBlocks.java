package work.lqdfxnet.lqdfxsextras.block;

import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import work.lqdfxnet.lqdfxsextras.block.stonecrusher.StoneCrusherBlock;
import work.lqdfxnet.lqdfxsextras.lqdfxsextras;
import work.lqdfxnet.lqdfxsextras.item.ModItems;
import work.lqdfxnet.lqdfxsextras.block.duct.DuctBlock;

import java.util.function.Function;

public class ModBlocks {

    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(lqdfxsextras.MODID);

    public static final DeferredBlock<Block> DUCT_BLOCK = registerBlock(
            "duct_block",
            properties ->  new DuctBlock(properties
                    .mapColor(MapColor.STONE)
                    .requiresCorrectToolForDrops()
                    .strength(3.0F, 4.8F)
                    .sound(SoundType.STONE)
                    .noOcclusion()
            ));

    public static final DeferredBlock<Block> STONE_CRUSHER_BLOCK = registerBlock(
            "stone_crusher_block",
            properties ->  new StoneCrusherBlock(properties
                    .mapColor(MapColor.STONE)
                    .requiresCorrectToolForDrops()
                    .strength(3.0F, 4.8F)
                    .sound(SoundType.STONE)
                    .noOcclusion()
            ));

    /* Nether Ore Blocks
     *  XP matches the vanilla overworld ore. Use the `properties` passed in (it carries the
     *  registry id) - ofFullCopy(...) makes a fresh Properties without one and crashes on startup. */

    public static final DeferredBlock<Block> STONE_QUARTZ_ORE = registerBlock(
            "stone_quartz_ore",
            properties -> new DropExperienceBlock(UniformInt.of(3, 7),properties
                    .mapColor(MapColor.NETHER)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops()
                    .strength(3.0F, 3.0F)
                    .sound(SoundType.NETHER_ORE)
            ));

    public static final DeferredBlock<Block> DEEPSLATE_QUARTZ_ORE = registerBlock(
            "deepslate_quartz_ore",
            properties -> new DropExperienceBlock(UniformInt.of(3, 7),properties
                    .mapColor(MapColor.NETHER)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops()
                    .strength(3.0F, 3.0F)
                    .sound(SoundType.NETHER_ORE)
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
            properties -> new RedStoneOreBlock(netherOreProperties(properties)
                    .randomTicks()
                    .lightLevel(state -> state.getValue(BlockStateProperties.LIT) ? 9 : 0)));

    private static DeferredBlock<Block> netherOre(String name, IntProvider xp) {
        return registerBlock(name, properties -> new DropExperienceBlock(xp, netherOreProperties(properties)));
    }

    /** Same values vanilla uses for nether quartz / nether gold ore. */
    private static BlockBehaviour.Properties netherOreProperties(BlockBehaviour.Properties properties) {
        return properties
                .mapColor(MapColor.NETHER)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .strength(3.0F, 3.0F)
                .sound(SoundType.NETHER_ORE);
    }

    private static <T extends Block> DeferredBlock<T> registerBlock(String name, Function<BlockBehaviour.Properties, T> function) {
        DeferredBlock<T> toReturn = BLOCKS.registerBlock(name, function);
        registerBlockItem(name, toReturn);
        return toReturn;
    }

    private static <T extends Block> void registerBlockItem(String name, DeferredBlock<T> block) {
        ModItems.ITEMS.registerItem(name, properties -> new BlockItem(block.get(), properties.useBlockDescriptionPrefix()));
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}