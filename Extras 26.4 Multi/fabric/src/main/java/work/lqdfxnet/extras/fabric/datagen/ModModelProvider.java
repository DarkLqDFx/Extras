package work.lqdfxnet.extras.fabric.datagen;

import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;
import work.lqdfxnet.extras.block.ModBlocks;
import work.lqdfxnet.extras.item.ModItems;


public class ModModelProvider extends FabricModelProvider {

    public ModModelProvider(FabricPackOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators blockModels) {
        // Vanilla ore re-skins live in their own file
        ModOreModels.register(blockModels);
    }

    @Override
    public void generateItemModels(ItemModelGenerators itemModels) {
        itemModels.generateFlatItem(ModItems.COPPER_DUST.asItem(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.DIAMOND_DUST.asItem(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.EMERALD_DUST.asItem(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.GOLD_DUST.asItem(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.IRON_DUST.asItem(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.LAPIS_LAZULI_DUST.asItem(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.QUARTZ_DUST.asItem(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.WITHER_SKELETON_FRAGMENTED_SKULL.asItem(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.TROWEL_ITEM.asItem(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.CHISEL_ITEM.asItem(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.MAGNET_TIER_1.asItem(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.MAGNET_TIER_2.asItem(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.MAGNET_TIER_3.asItem(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.SLEDGE_HAMMER_IRON.asItem(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.SLEDGE_HAMMER_DIAMOND.asItem(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.SLEDGE_HAMMER_NETHERITE.asItem(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.EXCAVATOR_IRON.asItem(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.EXCAVATOR_DIAMOND.asItem(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.EXCAVATOR_NETHERITE.asItem(), ModelTemplates.FLAT_HANDHELD_ITEM);

        // Duct block, filtered hopper + villager buckets are intentionally NOT generated here.
        // Their block state / model / item JSONs are handwritten in src/main/resources.
    }
}
