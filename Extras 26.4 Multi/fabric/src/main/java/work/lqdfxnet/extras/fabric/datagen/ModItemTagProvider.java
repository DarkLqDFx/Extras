package work.lqdfxnet.extras.fabric.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.extras.tag.ModTags;

import java.util.concurrent.CompletableFuture;

public class ModItemTagProvider extends FabricTagsProvider.ItemTagsProvider {
    public ModItemTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider);
    }

    // c:seeds, shared by NeoForge and Fabric
    private static final TagKey<Item> SEEDS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "seeds"));

    @Override
    protected void addTags(HolderLookup.@NonNull Provider registries) {
        // forceAddTag: these tags come from vanilla or the loader, so data generation can't check that they exist
        tag(ModTags.Items.TROWEL_BLACKLIST)
                .forceAddTag(SEEDS)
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
                .forceAddTag(ItemTags.CANDLES);

    }

    private static ResourceKey<Item> key(Item item) {
        return item.builtInRegistryHolder().key();
    }
}
