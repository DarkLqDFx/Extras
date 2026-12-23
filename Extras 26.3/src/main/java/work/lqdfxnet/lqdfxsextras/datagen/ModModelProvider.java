package work.lqdfxnet.lqdfxsextras.datagen;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.lqdfxsextras.block.ModBlocks;
import work.lqdfxnet.lqdfxsextras.block.mini.MiniBlock;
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
    protected void registerModels(@NonNull BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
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

        // Duct block, filtered hopper + villager buckets are intentionally NOT generated here.
        // Their block state / model / item JSONs are handwritten in src/main/resources.
    }

    /* */
    @Override
    protected @NonNull Stream<? extends Holder<Block>> getKnownBlocks() {
        return super.getKnownBlocks()
                .filter(holder -> holder.value() != ModBlocks.DUCT_BLOCK.get())
                .filter(holder -> holder.value() != ModBlocks.FILTERED_HOPPER.get())
                .filter(holder -> holder.value() != ModBlocks.STONE_CRUSHER_BLOCK.get())
                .filter(holder -> holder.value() != ModBlocks.SAWMILL.get())
                .filter(holder -> holder.value() != ModBlocks.GRASS_CARPET.get())
                .filter(holder -> !(holder.value() instanceof MiniBlock))
                .filter(holder -> ModBlocks.SLEEPING_BAGS.values().stream().noneMatch(bag -> bag.get() == holder.value()));
    }

    // Items the provider validates (every item listed here MUST get an item model from registerModels).
    // Remove everything whose item JSON is handwritten.
    @Override
    protected @NonNull Stream<? extends Holder<Item>> getKnownItems() {
        Set<Item> handWritten = Stream.concat(
                Stream.of(
                        ModBlocks.DUCT_BLOCK.get().asItem(),
                        ModBlocks.FILTERED_HOPPER.get().asItem(),
                        ModBlocks.STONE_CRUSHER_BLOCK.get().asItem(),
                        ModBlocks.GRASS_CARPET.get().asItem(),
                        ModBlocks.SAWMILL.get().asItem()
                ),

                ModItems.VILLAGER_BUCKET_BY_TYPE.values().stream().map(DeferredHolder::get)
        ).collect(Collectors.toSet());
        ModBlocks.SLEEPING_BAGS.values().forEach(bag -> handWritten.add(bag.get().asItem()));

        return super.getKnownItems()
                .filter(holder -> !(holder.value() instanceof BlockItem bi && bi.getBlock() instanceof MiniBlock))
                .filter(holder -> !handWritten.contains(holder.value()));
    }
}
