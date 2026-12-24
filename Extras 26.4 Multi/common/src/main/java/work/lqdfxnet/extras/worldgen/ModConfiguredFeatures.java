package work.lqdfxnet.extras.worldgen;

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
import work.lqdfxnet.extras.block.ModBlocks;
import work.lqdfxnet.extras.Lqdfxsextras;

public class ModConfiguredFeatures {
    /* Overworld Ores */
    public static final ResourceKey<Feature> GRANITE_QUARTZ_ORE_KEY = registerKey("granite_quartz_ore_key");
    public static final ResourceKey<Feature> DEEPSLATE_QUARTZ_ORE_KEY = registerKey("deepslate_quartz_ore_key");

    /* Nether Ores */
    // Nothing added yet

    /* End Ores */
    // Nothing added yet

    public static void bootstrap(BootstrapContext<Feature> context) {
        // size = vein (blocks max)
        /* Overworld Ores */
        context.register(GRANITE_QUARTZ_ORE_KEY, ore(blockMatch(Blocks.GRANITE), ModBlocks.GRANITE_QUARTZ_ORE.asBlock(), 12));
        context.register(DEEPSLATE_QUARTZ_ORE_KEY, ore(tagMatch(BlockTags.DEEPSLATE_ORE_REPLACEABLES), ModBlocks.DEEPSLATE_QUARTZ_ORE.asBlock(), 6));
    }

    public static ResourceKey<Feature> registerKey(String name) {
        return ResourceKey.create(Registries.FEATURE, Lqdfxsextras.id(name));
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
