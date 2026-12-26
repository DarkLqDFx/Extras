package work.lqdfxnet.extras.tag;

import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import work.lqdfxnet.extras.Lqdfxsextras;

public class ModTags {
    public static class Items {

        public static final TagKey<Item> TROWEL_BLACKLIST = createTag("trowel_blacklist");

        public static final TagKey<Item> CANDLES = createTag("candles");

        // What fits in the tool and weapon slots of an upgraded backpack
        public static final TagKey<Item> BACKPACK_TOOLS = createTag("backpack_tools");

        // Shared by NeoForge and Fabric. Any of these makes the Stone Crusher faster.
        public static final TagKey<Item> LAVA_BUCKETS =
                TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "buckets/lava"));

        private static TagKey<Item> createTag(String name) {
            return TagKey.create(Registries.ITEM, Lqdfxsextras.id(name));
        }
    }

    public static class Blocks {

        public static final  TagKey<Block> CHISEL_BLACKLIST = createTag("chisel_blacklist");

        // Blocks the Filtered Hopper may pull items from (the block directly above it).
        public static final TagKey<Block> FILTER_PULL_SOURCES = createTag("filter_pull_sources");

        private static TagKey<Block> createTag(String name) {
            return TagKey.create(Registries.BLOCK, Lqdfxsextras.id(name));
        }
    }

    public static class EntityTypes {

        // Mobs that sometimes spawn with a backpack on
        public static final TagKey<EntityType<?>> WEARS_BACKPACKS =
                TagKey.create(Registries.ENTITY_TYPE, Lqdfxsextras.id("wears_backpacks"));
    }
}
