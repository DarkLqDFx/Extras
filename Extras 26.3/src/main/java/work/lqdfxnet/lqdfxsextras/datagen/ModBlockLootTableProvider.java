package work.lqdfxnet.lqdfxsextras.datagen;

import net.minecraft.core.Holder;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.world.flag.FeatureFlags;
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
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.lqdfxsextras.block.ModBlocks;

import java.util.Set;

public class ModBlockLootTableProvider extends BlockLootSubProvider {

    // 26.3: takes a LootTableSubProvider.Context instead of a HolderLookup.Provider
    public ModBlockLootTableProvider(LootTableSubProvider.Context output) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), output);
    }

    @Override
    protected void generate() {
        dropSelf(ModBlocks.DUCT_BLOCK.get());
        dropSelf(ModBlocks.FILTERED_HOPPER.get());
        dropSelf(ModBlocks.STONE_CRUSHER_BLOCK.get());
        dropSelf(ModBlocks.SAWMILL.get());
        dropSelf(ModBlocks.GRASS_CARPET.get());

        // Sleeping bags: like vanilla beds, only the head half drops the item
        ModBlocks.SLEEPING_BAGS.values().forEach(bag -> add(bag.get(),
                block -> createSinglePropConditionTable(block, AbstractBedBlock.PART, BedPart.HEAD)));

        /* Custom Ore Drops */
        add(ModBlocks.GRANITE_QUARTZ_ORE.get(),       block -> createOreDrop(block, Items.QUARTZ));
        add(ModBlocks.DEEPSLATE_QUARTZ_ORE.get(),   block -> createOreDrop(block, Items.QUARTZ));

        add(ModBlocks.NETHER_COAL_ORE.get(),      block -> createOreDrop(block, Items.COAL));
        add(ModBlocks.NETHER_DIAMOND_ORE.get(),     block -> createOreDrop(block, Items.DIAMOND));
        add(ModBlocks.NETHER_EMERALD_ORE.get(),     block -> createOreDrop(block, Items.EMERALD));

        add(ModBlocks.NETHER_COPPER_ORE.get(),      block -> createMultipleOreDrops(block, Items.COPPER_NUGGET, 2, 5));
        add(ModBlocks.NETHER_IRON_ORE.get(),        block -> createMultipleOreDrops(block, Items.IRON_NUGGET, 2, 6));
        add(ModBlocks.NETHER_LAPIS_ORE.get(),       block -> createMultipleOreDrops(block, Items.LAPIS_LAZULI, 4, 9));
        add(ModBlocks.NETHER_REDSTONE_ORE.get(),    block -> createMultipleOreDrops(block, Items.REDSTONE, 4, 5));




    }

    protected LootTable.Builder createMultipleOreDrops(Block pBlock, Item item, int minDrops, int maxDrops) {
        return this.createSilkTouchDispatchTable(pBlock,
                this.applyExplosionDecay(pBlock, LootItem.lootTableItem(item)
                        .apply(SetItemCountFunction.setCount(ContextIntProviders.between(minDrops, maxDrops)))
                        .apply(ApplyBonusCount.addOreBonusCount(enchantments.getOrThrow(Enchantments.FORTUNE)))));
    }

    @Override
    protected @NonNull Iterable<Block> getKnownBlocks() {
        return ModBlocks.BLOCKS.getEntries().stream().map(Holder::value)::iterator;
    }
}
