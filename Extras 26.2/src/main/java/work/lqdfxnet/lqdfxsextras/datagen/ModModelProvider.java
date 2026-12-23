package work.lqdfxnet.lqdfxsextras.datagen;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import work.lqdfxnet.lqdfxsextras.block.ModBlocks;
import work.lqdfxnet.lqdfxsextras.item.ModItems;
import work.lqdfxnet.lqdfxsextras.lqdfxsextras;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ModModelProvider extends ModelProvider {

    public ModModelProvider(PackOutput output) {
        super(output, lqdfxsextras.MODID);
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        itemModels.generateFlatItem(ModItems.COPPER_DUST.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.DIAMOND_DUST.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.EMERALD_DUST.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.GOLD_DUST.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.IRON_DUST.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.LAPIS_LAZULI_DUST.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.QUARTZ_DUST.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.WITHER_SKELETON_FRAGMENTED_SKULL.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.TROWEL_ITEM.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.CHISEL_ITEM.get(), ModelTemplates.FLAT_ITEM);

        // Vanilla ore re-skins live in their own file
        ModOreModels.register(blockModels);

        // Duct block + villager buckets are intentionally NOT generated here.
        // Their blockstate / model / item JSONs are handwritten in src/main/resources.
    }

    /* */
    @Override
    protected Stream<? extends Holder<Block>> getKnownBlocks() {
        return super.getKnownBlocks()
                .filter(holder -> holder.value() != ModBlocks.DUCT_BLOCK.get())
                .filter(holder -> holder.value() != ModBlocks.STONE_CRUSHER_BLOCK.get());
    }

    /**
     * Items the provider validates (every item listed here MUST get an item model from registerModels).
     * Remove everything whose item JSON is handwritten.
     */
    @Override
    protected Stream<? extends Holder<Item>> getKnownItems() {
        Set<Item> handWritten = Stream.concat(
                Stream.of(ModBlocks.DUCT_BLOCK.get().asItem(), ModBlocks.STONE_CRUSHER_BLOCK.get().asItem()),
                ModItems.VILLAGER_BUCKET_BY_TYPE.values().stream().map(item -> item.get())
        ).collect(Collectors.toSet());

        return super.getKnownItems()
                .filter(holder -> !handWritten.contains(holder.value()));
    }
}
