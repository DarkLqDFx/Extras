package work.lqdfxnet.lqdfxsextras.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ItemTagsProvider;
import work.lqdfxnet.lqdfxsextras.lqdfxsextras;
import work.lqdfxnet.lqdfxsextras.tag.ModTags;

import java.util.concurrent.CompletableFuture;

public class ModItemTagProvider extends ItemTagsProvider {
    public ModItemTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, lqdfxsextras.MODID);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        tag(ModTags.Items.TROWEL_BLACKLIST)
                .addTag(Tags.Items.SEEDS)
                .addTag(ModTags.Items.CANDLES)
                .add(Items.REDSTONE)
                .add(Items.STRING)
                .add(Items.CARROT)
                .add(Items.POTATO)
                .add(Items.SWEET_BERRIES)
                .add(Items.COCOA_BEANS)
                .add(Items.NETHER_WART)
                .add(Items.TORCH)
                .add(Items.LANTERN)
                .add(Items.SOUL_LANTERN)
                .add(Items.RAIL)
                .add(Items.ACTIVATOR_RAIL)
                .add(Items.DETECTOR_RAIL)
                .add(Items.POWERED_RAIL);

        tag(ModTags.Items.CANDLES)
                .add(Items.CANDLE)
                .add(Items.BLACK_CANDLE)
                .add(Items.CYAN_CANDLE)
                .add(Items.BLUE_CANDLE)
                .add(Items.BROWN_CANDLE)
                .add(Items.GRAY_CANDLE)
                .add(Items.GREEN_CANDLE)
                .add(Items.LIME_CANDLE)
                .add(Items.MAGENTA_CANDLE)
                .add(Items.ORANGE_CANDLE)
                .add(Items.PINK_CANDLE)
                .add(Items.PURPLE_CANDLE)
                .add(Items.RED_CANDLE)
                .add(Items.WHITE_CANDLE)
                .add(Items.YELLOW_CANDLE)
                .add(Items.LIGHT_BLUE_CANDLE)
                .add(Items.LIGHT_GRAY_CANDLE);

    }

}
