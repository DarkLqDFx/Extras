package work.lqdfxnet.lqdfxsextras.datagen;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import work.lqdfxnet.lqdfxsextras.block.ModBlocks;

import java.util.Set;

public class ModBlockLootTableProvider extends BlockLootSubProvider {

    public ModBlockLootTableProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        dropSelf(ModBlocks.DUCT_BLOCK.get());
        dropSelf(ModBlocks.STONE_CRUSHER_BLOCK.get());

        /* Custom Ore Drops */
        add(ModBlocks.STONE_QUARTZ_ORE.get(),       block -> createMultipleOreDrops(block, Items.QUARTZ, 2, 5));
        add(ModBlocks.DEEPSLATE_QUARTZ_ORE.get(),   block -> createMultipleOreDrops(block, Items.QUARTZ, 2, 5));

        add(ModBlocks.NETHER_COAL_ORE.get(),        block -> createMultipleOreDrops(block, Items.COAL, 2, 5));
        add(ModBlocks.NETHER_COPPER_ORE.get(),      block -> createMultipleOreDrops(block, Items.RAW_COPPER, 2, 5));
        add(ModBlocks.NETHER_DIAMOND_ORE.get(),     block -> createMultipleOreDrops(block, Items.DIAMOND, 1, 1));
        add(ModBlocks.NETHER_EMERALD_ORE.get(),     block -> createMultipleOreDrops(block, Items.EMERALD, 2, 5));
        add(ModBlocks.NETHER_IRON_ORE.get(),        block -> createMultipleOreDrops(block, Items.RAW_IRON, 2, 5));
        add(ModBlocks.NETHER_LAPIS_ORE.get(),       block -> createMultipleOreDrops(block, Items.LAPIS_LAZULI, 4, 9));
        add(ModBlocks.NETHER_REDSTONE_ORE.get(),    block -> createMultipleOreDrops(block, Items.REDSTONE, 4, 5));


    }

    protected LootTable.Builder createMultipleOreDrops(Block pBlock, Item item, float minDrops, float maxDrops) {
        HolderLookup.RegistryLookup<Enchantment> registrylookup = this.registries.lookupOrThrow(Registries.ENCHANTMENT);
        return this.createSilkTouchDispatchTable(pBlock,
                this.applyExplosionDecay(pBlock, LootItem.lootTableItem(item)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(minDrops, maxDrops)))
                        .apply(ApplyBonusCount.addOreBonusCount(registrylookup.getOrThrow(Enchantments.FORTUNE)))));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return ModBlocks.BLOCKS.getEntries().stream().map(Holder::value)::iterator;
    }
}
