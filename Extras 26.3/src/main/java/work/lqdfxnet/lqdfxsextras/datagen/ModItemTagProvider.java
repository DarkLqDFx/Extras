package work.lqdfxnet.lqdfxsextras.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ItemTagsProvider;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.lqdfxsextras.lqdfxsextras;
import work.lqdfxnet.lqdfxsextras.tag.ModTags;

import java.util.concurrent.CompletableFuture;

public class ModItemTagProvider extends ItemTagsProvider {
    public ModItemTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, lqdfxsextras.MODID);
    }

    @Override
    protected void addTags(HolderLookup.@NonNull Provider registries) {
        tag(ModTags.Items.TROWEL_BLACKLIST)
                .addTag(Tags.Items.SEEDS)
                .addTag(ModTags.Items.CANDLES)
                .add(key(Items.REDSTONE))
                .add(key(Items.STRING))
                .add(key(Items.CARROT))
                .add(key(Items.POTATO))
                .add(key(Items.SWEET_BERRIES))
                .add(key(Items.COCOA_BEANS))
                .add(key(Items.NETHER_WART))
                .add(key(Items.TORCH))
                .add(key(Items.LANTERN))
                .add(key(Items.SOUL_LANTERN))
                .add(key(Items.RAIL))
                .add(key(Items.ACTIVATOR_RAIL))
                .add(key(Items.DETECTOR_RAIL))
                .add(key(Items.POWERED_RAIL));

        tag(ModTags.Items.CANDLES)
                .addTag(ItemTags.CANDLES);

    }

    private static ResourceKey<Item> key(Item item) {
        return item.builtInRegistryHolder().key();
    }
}
