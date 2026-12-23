package work.lqdfxnet.lqdfxsextras.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.lqdfxsextras.block.ModBlocks;
import work.lqdfxnet.lqdfxsextras.lqdfxsextras;
import work.lqdfxnet.lqdfxsextras.tag.ModTags;

import java.util.concurrent.CompletableFuture;

public class ModBlockTagProvider extends BlockTagsProvider {

    public ModBlockTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, lqdfxsextras.MODID);
    }

    @Override
    protected void addTags(HolderLookup.@NonNull Provider registries) {
        ModBlocks.SLEEPING_BAGS.values().forEach(bag -> tag(BlockTags.BEDS).add(bag.key()));

        tag(BlockTags.MINEABLE_WITH_AXE)
                .add(ModBlocks.SAWMILL.key());

        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(ModBlocks.DUCT_BLOCK.key())
                .add(ModBlocks.FILTERED_HOPPER.key())
                .add(ModBlocks.STONE_CRUSHER_BLOCK.key())

                /* Custom Ores */
                .add(ModBlocks.DEEPSLATE_QUARTZ_ORE.key())
                .add(ModBlocks.NETHER_COAL_ORE.key())
                .add(ModBlocks.NETHER_COPPER_ORE.key())
                .add(ModBlocks.NETHER_DIAMOND_ORE.key())
                .add(ModBlocks.NETHER_EMERALD_ORE.key())
                .add(ModBlocks.NETHER_IRON_ORE.key())
                .add(ModBlocks.NETHER_LAPIS_ORE.key())
                .add(ModBlocks.NETHER_REDSTONE_ORE.key())
                .add(ModBlocks.GRANITE_QUARTZ_ORE.key())
                .add(ModBlocks.DEEPSLATE_QUARTZ_ORE.key());


        // What the Filtered Hopper can pull from. Add other inventories here later.
        tag(ModTags.Blocks.FILTER_PULL_SOURCES)
                .add(Blocks.HOPPER.builtInRegistryHolder().key())
                .add(Blocks.BARREL.builtInRegistryHolder().key())
                .add(Blocks.DROPPER.builtInRegistryHolder().key())
                .add(Blocks.DISPENSER.builtInRegistryHolder().key())
                .add(ModBlocks.DUCT_BLOCK.key())
                .add(Blocks.CHEST.builtInRegistryHolder().key());

        tag(ModTags.Blocks.CHISEL_BLACKLIST)
                .addTag(Tags.BlockItems.ORES.block());
                //.add(Blocks.BUDDING_AMETHYST);

        tag(Tags.BlockItems.ORES.block())
                .add(ModBlocks.DEEPSLATE_QUARTZ_ORE.key())
                .add(ModBlocks.NETHER_COAL_ORE.key())
                .add(ModBlocks.NETHER_COPPER_ORE.key())
                .add(ModBlocks.NETHER_DIAMOND_ORE.key())
                .add(ModBlocks.NETHER_EMERALD_ORE.key())
                .add(ModBlocks.NETHER_IRON_ORE.key())
                .add(ModBlocks.NETHER_LAPIS_ORE.key())
                .add(ModBlocks.NETHER_REDSTONE_ORE.key())
                .add(ModBlocks.GRANITE_QUARTZ_ORE.key())
                .add(ModBlocks.DEEPSLATE_QUARTZ_ORE.key());
    }
}
