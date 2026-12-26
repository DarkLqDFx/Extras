package work.lqdfxnet.extras.fabric.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.AbstractBedBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import work.lqdfxnet.extras.block.ModBlocks;


import java.util.List;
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
        dropSelf(ModBlocks.ENDER_PACK.asBlock());

        // Backpacks: keep their contents, colour and name. They always drop, also from an explosion
        for (Block backpack : List.of(ModBlocks.BACKPACK.asBlock(), ModBlocks.UPGRADED_BACKPACK.asBlock())) {
            add(backpack, block -> LootTable.lootTable().withPool(LootPool.lootPool()
                    .setRolls(ContextIntProviders.exactly(1))
                    .add(LootItem.lootTableItem(block).apply(
                            CopyComponentsFunction.copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY)
                                    .include(DataComponents.CUSTOM_NAME)
                                    .include(DataComponents.CONTAINER)
                                    .include(DataComponents.CONTAINER_LOOT)
                                    .include(DataComponents.LOCK)
                                    .include(DataComponents.DYED_COLOR)))));
        }

        // Sleeping bags: like vanilla beds, only the head half drops the item
        ModBlocks.SLEEPING_BAGS.values().forEach(bag -> add(bag.asBlock(),
                block -> createSinglePropConditionTable(block, AbstractBedBlock.PART, BedPart.HEAD)));

        /* Custom Ore Drops */
        add(ModBlocks.GRANITE_QUARTZ_ORE.asBlock(),       block -> createOreDrop(block, Items.QUARTZ));
        add(ModBlocks.DEEPSLATE_QUARTZ_ORE.asBlock(),   block -> createOreDrop(block, Items.QUARTZ));
    }

    // Gives each table its own random sequence, like vanilla's loot table provider does
    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
        super.generate((key, table) -> output.accept(key, table.setRandomSequence(key.identifier())));
    }
}
