package work.lqdfxnet.extras.fabric.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.AbstractBedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import work.lqdfxnet.extras.block.ModBlocks;


import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public class ModBlockLootTableProvider extends FabricBlockLootSubProvider {

    public ModBlockLootTableProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public void generate() {
        dropSelf(ModBlocks.DUCT_BLOCK.asBlock());
        dropSelf(ModBlocks.FILTERED_HOPPER.asBlock());
        dropSelf(ModBlocks.STONE_CRUSHER_BLOCK.asBlock());
        dropSelf(ModBlocks.SAWMILL.asBlock());
        dropSelf(ModBlocks.GRASS_CARPET.asBlock());

        // Sleeping bags: like vanilla beds, only the head half drops the item
        ModBlocks.SLEEPING_BAGS.values().forEach(bag -> add(bag.asBlock(),
                block -> createSinglePropConditionTable(block, AbstractBedBlock.PART, BedPart.HEAD)));

        /* Custom Ore Drops */
        add(ModBlocks.GRANITE_QUARTZ_ORE.asBlock(),       block -> createOreDrop(block, Items.QUARTZ));
        add(ModBlocks.DEEPSLATE_QUARTZ_ORE.asBlock(),   block -> createOreDrop(block, Items.QUARTZ));

        add(ModBlocks.NETHER_COAL_ORE.asBlock(),      block -> createOreDrop(block, Items.COAL));
        add(ModBlocks.NETHER_DIAMOND_ORE.asBlock(),     block -> createOreDrop(block, Items.DIAMOND));
        add(ModBlocks.NETHER_EMERALD_ORE.asBlock(),     block -> createOreDrop(block, Items.EMERALD));

        add(ModBlocks.NETHER_COPPER_ORE.asBlock(),      block -> createMultipleOreDrops(block, Items.COPPER_NUGGET, 2, 5));
        add(ModBlocks.NETHER_IRON_ORE.asBlock(),        block -> createMultipleOreDrops(block, Items.IRON_NUGGET, 2, 6));
        add(ModBlocks.NETHER_LAPIS_ORE.asBlock(),       block -> createMultipleOreDrops(block, Items.LAPIS_LAZULI, 4, 9));
        add(ModBlocks.NETHER_REDSTONE_ORE.asBlock(),    block -> createMultipleOreDrops(block, Items.REDSTONE, 4, 5));
    }

    // Gives each table its own random sequence, like vanilla's loot table provider does
    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
        super.generate((key, table) -> output.accept(key, table.setRandomSequence(key.identifier())));
    }

    protected LootTable.Builder createMultipleOreDrops(Block pBlock, Item item, int minDrops, int maxDrops) {
        return this.createSilkTouchDispatchTable(pBlock,
                this.applyExplosionDecay(pBlock, LootItem.lootTableItem(item)
                        .apply(SetItemCountFunction.setCount(ContextIntProviders.between(minDrops, maxDrops)))
                        .apply(ApplyBonusCount.addOreBonusCount(enchantments.getOrThrow(Enchantments.FORTUNE)))));
    }
}
