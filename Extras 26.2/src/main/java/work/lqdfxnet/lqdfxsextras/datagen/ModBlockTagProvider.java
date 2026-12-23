package work.lqdfxnet.lqdfxsextras.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import work.lqdfxnet.lqdfxsextras.block.ModBlocks;
import work.lqdfxnet.lqdfxsextras.lqdfxsextras;
import work.lqdfxnet.lqdfxsextras.tag.ModTags;

import java.util.concurrent.CompletableFuture;

public class ModBlockTagProvider extends BlockTagsProvider {

    public ModBlockTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, lqdfxsextras.MODID);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(ModBlocks.DUCT_BLOCK.get())
                .add(ModBlocks.STONE_CRUSHER_BLOCK.get())

                /* Custom Ores */
                .add(ModBlocks.DEEPSLATE_QUARTZ_ORE.get())
                .add(ModBlocks.NETHER_COAL_ORE.get())
                .add(ModBlocks.NETHER_COPPER_ORE.get())
                .add(ModBlocks.NETHER_DIAMOND_ORE.get())
                .add(ModBlocks.NETHER_EMERALD_ORE.get())
                .add(ModBlocks.NETHER_IRON_ORE.get())
                .add(ModBlocks.NETHER_LAPIS_ORE.get())
                .add(ModBlocks.NETHER_REDSTONE_ORE.get())
                .add(ModBlocks.STONE_QUARTZ_ORE.get());

        tag(ModTags.Blocks.CHISEL_BLACKLIST)
                .addTag(Tags.Blocks.ORES)
                .add(Blocks.BUDDING_AMETHYST);

        tag(Tags.Blocks.ORES)
                .add(ModBlocks.DEEPSLATE_QUARTZ_ORE.get())
                .add(ModBlocks.NETHER_COAL_ORE.get())
                .add(ModBlocks.NETHER_COPPER_ORE.get())
                .add(ModBlocks.NETHER_DIAMOND_ORE.get())
                .add(ModBlocks.NETHER_EMERALD_ORE.get())
                .add(ModBlocks.NETHER_IRON_ORE.get())
                .add(ModBlocks.NETHER_LAPIS_ORE.get())
                .add(ModBlocks.NETHER_REDSTONE_ORE.get())
                .add(ModBlocks.STONE_QUARTZ_ORE.get());
    }
}
