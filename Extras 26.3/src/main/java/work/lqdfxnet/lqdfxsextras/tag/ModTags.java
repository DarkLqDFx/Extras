package work.lqdfxnet.lqdfxsextras.tag;

import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import work.lqdfxnet.lqdfxsextras.lqdfxsextras;

public class ModTags {
    public static class Items {

        public static final TagKey<Item> TROWEL_BLACKLIST = createTag("trowel_blacklist");

        public static final TagKey<Item> CANDLES = createTag("candles");

        private static TagKey<Item> createTag(String name) {
            return ItemTags.create(Identifier.fromNamespaceAndPath(lqdfxsextras.MODID, name));
        }
    }

    public static class Blocks {

        public static final  TagKey<Block> CHISEL_BLACKLIST = createTag("chisel_blacklist");

        // Blocks the Filtered Hopper may pull items from (the block directly above it).
        public static final TagKey<Block> FILTER_PULL_SOURCES = createTag("filter_pull_sources");

        private static TagKey<Block> createTag(String name) {
            return BlockTags.create(Identifier.fromNamespaceAndPath(lqdfxsextras.MODID, name));
        }
    }
}
