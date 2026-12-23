package work.lqdfxnet.extras.fabric.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.extras.block.ModBlocks;
import work.lqdfxnet.extras.tag.ModTags;

import java.util.concurrent.CompletableFuture;

public class ModBlockTagProvider extends FabricTagsProvider.BlockTagsProvider {

    public ModBlockTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider);
    }

    // c:ores, shared by NeoForge and Fabric
    private static final TagKey<Block> ORES = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("c", "ores"));

    @Override
    protected void addTags(HolderLookup.@NonNull Provider registries) {
        ModBlocks.SLEEPING_BAGS.values().forEach(bag -> tag(BlockTags.BEDS).add(bag.asResourceKey()));

        tag(BlockTags.MINEABLE_WITH_AXE)
                .add(ModBlocks.SAWMILL.asResourceKey());

        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(ModBlocks.DUCT_BLOCK.asResourceKey())
                .add(ModBlocks.FILTERED_HOPPER.asResourceKey())
                .add(ModBlocks.STONE_CRUSHER_BLOCK.asResourceKey())

                /* Custom Ores */
                .add(ModBlocks.DEEPSLATE_QUARTZ_ORE.asResourceKey())
                .add(ModBlocks.NETHER_COAL_ORE.asResourceKey())
                .add(ModBlocks.NETHER_COPPER_ORE.asResourceKey())
                .add(ModBlocks.NETHER_DIAMOND_ORE.asResourceKey())
                .add(ModBlocks.NETHER_EMERALD_ORE.asResourceKey())
                .add(ModBlocks.NETHER_IRON_ORE.asResourceKey())
                .add(ModBlocks.NETHER_LAPIS_ORE.asResourceKey())
                .add(ModBlocks.NETHER_REDSTONE_ORE.asResourceKey())
                .add(ModBlocks.GRANITE_QUARTZ_ORE.asResourceKey())
                .add(ModBlocks.DEEPSLATE_QUARTZ_ORE.asResourceKey());


        // What the Filtered Hopper can pull from. Add other inventories here later.
        tag(ModTags.Blocks.FILTER_PULL_SOURCES)
                .add(Blocks.HOPPER.builtInRegistryHolder().key())
                .add(Blocks.BARREL.builtInRegistryHolder().key())
                .add(Blocks.DROPPER.builtInRegistryHolder().key())
                .add(Blocks.DISPENSER.builtInRegistryHolder().key())
                .add(ModBlocks.DUCT_BLOCK.asResourceKey())
                .add(Blocks.CHEST.builtInRegistryHolder().key());

        tag(ModTags.Blocks.CHISEL_BLACKLIST)
                .addTag(ORES);
                //.add(Blocks.BUDDING_AMETHYST);

        tag(ORES)
                .add(ModBlocks.DEEPSLATE_QUARTZ_ORE.asResourceKey())
                .add(ModBlocks.NETHER_COAL_ORE.asResourceKey())
                .add(ModBlocks.NETHER_COPPER_ORE.asResourceKey())
                .add(ModBlocks.NETHER_DIAMOND_ORE.asResourceKey())
                .add(ModBlocks.NETHER_EMERALD_ORE.asResourceKey())
                .add(ModBlocks.NETHER_IRON_ORE.asResourceKey())
                .add(ModBlocks.NETHER_LAPIS_ORE.asResourceKey())
                .add(ModBlocks.NETHER_REDSTONE_ORE.asResourceKey())
                .add(ModBlocks.GRANITE_QUARTZ_ORE.asResourceKey())
                .add(ModBlocks.DEEPSLATE_QUARTZ_ORE.asResourceKey());
    }
}
