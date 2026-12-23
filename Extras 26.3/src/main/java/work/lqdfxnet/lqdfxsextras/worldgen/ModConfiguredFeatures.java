package work.lqdfxnet.lqdfxsextras.worldgen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import work.lqdfxnet.lqdfxsextras.block.ModBlocks;
import work.lqdfxnet.lqdfxsextras.lqdfxsextras;

public class ModConfiguredFeatures {
    /* Overworld Ores */
    public static final ResourceKey<Feature> GRANITE_QUARTZ_ORE_KEY = registerKey("granite_quartz_ore_key");
    public static final ResourceKey<Feature> DEEPSLATE_QUARTZ_ORE_KEY = registerKey("deepslate_quartz_ore_key");

    /* Nether Ores */
    public static final ResourceKey<Feature> NETHER_COAL_ORE_KEY = registerKey("nether_coal_ore_key");
    public static final ResourceKey<Feature> NETHER_COPPER_ORE_KEY = registerKey("nether_copper_ore_key");
    public static final ResourceKey<Feature> NETHER_DIAMOND_ORE_KEY = registerKey("nether_diamond_ore_key");
    public static final ResourceKey<Feature> NETHER_EMERALD_ORE_KEY = registerKey("nether_emerald_ore_key");
    public static final ResourceKey<Feature> NETHER_IRON_ORE_KEY = registerKey("nether_iron_ore_key");
    public static final ResourceKey<Feature> NETHER_LAPIS_ORE_KEY = registerKey("nether_lapis_ore_key");
    public static final ResourceKey<Feature> NETHER_REDSTONE_ORE_KEY = registerKey("nether_redstone_ore_key");

    /* End Ores */
    // Nothing added yet

    public static void bootstrap(BootstrapContext<Feature> context) {
        // size = vein (blocks max)
        /* Overworld Ores */
        context.register(GRANITE_QUARTZ_ORE_KEY, ore(blockMatch(Blocks.GRANITE), ModBlocks.GRANITE_QUARTZ_ORE.get(), 12));
        context.register(DEEPSLATE_QUARTZ_ORE_KEY, ore(tagMatch(BlockTags.DEEPSLATE_ORE_REPLACEABLES), ModBlocks.DEEPSLATE_QUARTZ_ORE.get(), 6));

        /* Nether Ores */
        context.register(NETHER_COAL_ORE_KEY, ore(tagMatch(BlockTags.BASE_STONE_NETHER), ModBlocks.NETHER_COAL_ORE.get(), 12));
        context.register(NETHER_COPPER_ORE_KEY, ore(tagMatch(BlockTags.BASE_STONE_NETHER), ModBlocks.NETHER_COPPER_ORE.get(), 10));
        context.register(NETHER_DIAMOND_ORE_KEY, ore(blockMatch(Blocks.BASALT), ModBlocks.NETHER_DIAMOND_ORE.get(), 4));
        context.register(NETHER_EMERALD_ORE_KEY, ore(tagMatch(BlockTags.BASE_STONE_NETHER), ModBlocks.NETHER_EMERALD_ORE.get(), 3));
        context.register(NETHER_IRON_ORE_KEY, ore(tagMatch(BlockTags.BASE_STONE_NETHER), ModBlocks.NETHER_IRON_ORE.get(), 8));
        context.register(NETHER_LAPIS_ORE_KEY, ore(tagMatch(BlockTags.BASE_STONE_NETHER), ModBlocks.NETHER_LAPIS_ORE.get(), 7));
        context.register(NETHER_REDSTONE_ORE_KEY, ore(tagMatch(BlockTags.BASE_STONE_NETHER), ModBlocks.NETHER_REDSTONE_ORE.get(), 6));
    }

    public static ResourceKey<Feature> registerKey(String name) {
        return ResourceKey.create(Registries.FEATURE, Identifier.fromNamespaceAndPath(lqdfxsextras.MODID, name));
    }

    /* -----------------------------------------------------------
     * Helpers
     * ----------------------------------------------------------- */
    private static Feature ore(JsonObject target, Block ore, int size) {
        JsonObject replacement = new JsonObject();
        replacement.addProperty("state", BuiltInRegistries.BLOCK.getKey(ore).toString());
        replacement.add("target", target);

        JsonArray targets = new JsonArray();
        targets.add(replacement);

        JsonObject json = new JsonObject();
        json.addProperty("type", "minecraft:ore");
        json.addProperty("size", size);
        json.addProperty("discard_chance_on_air_exposure", 0.0F);
        json.add("targets", targets);

        return Feature.DIRECT_CODEC.parse(JsonOps.INSTANCE, json).getOrThrow();
    }

    private static JsonObject tagMatch(TagKey<Block> tag) {
        JsonObject rule = new JsonObject();
        rule.addProperty("predicate_type", "minecraft:tag_match");
        rule.addProperty("tag", tag.location().toString());
        return rule;
    }

    private static JsonObject blockMatch(Block block) {
        JsonObject rule = new JsonObject();
        rule.addProperty("predicate_type", "minecraft:block_match");
        rule.addProperty("block", BuiltInRegistries.BLOCK.getKey(block).toString());
        return rule;
    }
}
