package work.lqdfxnet.extras.fabric.datagen;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;

import static work.lqdfxnet.extras.fabric.datagen.SawingRecipeBuilder.sawing;

/**
 * All Sawmill recipes. Called from ModRecipeProvider#buildRecipes:
 *     ModSawingRecipes.buildRecipes(output);
 * For every wood type in WOODS this generates:
 *   - logs / wood (and their stripped versions) -> planks, at a better rate than crafting
 *   - log -> stripped log, wood -> stripped wood
 *   - planks -> every wood variant in VARIANTS
 *   - logs / wood (and their stripped versions) -> every wood variant in VARIANTS, as if the log had
 *     first been sawn into planks (1 log = 6 planks = 6 stairs / 12 slabs / ...)
 *   - stripped log -> shelves
 * Items are looked up by name ("oak" + "_stairs" = minecraft:oak_stairs). If a name doesn't exist,
 * datagen stops with a clear error instead of silently writing a broken recipe.
 */
public final class ModSawingRecipes {

    // Tweak yields here
    private static final int PLANKS_PER_LOG = 6;             // crafting table gives 4
    private static final int PLANKS_PER_BAMBOO = 3;          // crafting table gives 2
    private static final int SHELVES_PER_STRIPPED_LOG = 2;   // crafting table gives 1 (6 stripped logs -> 6 shelves)

    // Planks -> variant. Count = how many you get from ONE plank
    private record Variant(String suffix, int count) {}

    private static final List<Variant> VARIANTS = List.of(
            new Variant("_stairs", 1),
            new Variant("_slab", 2),
            new Variant("_fence", 1),
            new Variant("_fence_gate", 1),
            new Variant("_door", 1),
            new Variant("_trapdoor", 1),
            new Variant("_button", 1),
            new Variant("_pressure_plate", 1),
            new Variant("_sign", 1));

    /**
     * One wood type. Names are the vanilla item ids without "minecraft:".
     *
     * @param name      the prefix used for planks and variants ("oak" -> oak_planks, oak_stairs, ...)
     * @param log       log / stem / bamboo block
     * @param wood      the bark-on-all-sides block, or null if there is none (bamboo)
     */
    private record Wood(String name, String log, String wood, int planksPerLog) {}

    private static final List<Wood> WOODS = List.of(
            new Wood("oak", "oak_log", "oak_wood", PLANKS_PER_LOG),
            new Wood("spruce", "spruce_log", "spruce_wood", PLANKS_PER_LOG),
            new Wood("birch", "birch_log", "birch_wood", PLANKS_PER_LOG),
            new Wood("jungle", "jungle_log", "jungle_wood", PLANKS_PER_LOG),
            new Wood("acacia", "acacia_log", "acacia_wood", PLANKS_PER_LOG),
            new Wood("dark_oak", "dark_oak_log", "dark_oak_wood", PLANKS_PER_LOG),
            new Wood("pale_oak", "pale_oak_log", "pale_oak_wood", PLANKS_PER_LOG),
            new Wood("mangrove", "mangrove_log", "mangrove_wood", PLANKS_PER_LOG),
            new Wood("cherry", "cherry_log", "cherry_wood", PLANKS_PER_LOG),
            new Wood("poplar", "poplar_log", "poplar_wood", PLANKS_PER_LOG),
            new Wood("crimson", "crimson_stem", "crimson_hyphae", PLANKS_PER_LOG),
            new Wood("warped", "warped_stem", "warped_hyphae", PLANKS_PER_LOG),
            new Wood("bamboo", "bamboo_block", null, PLANKS_PER_BAMBOO));

    private ModSawingRecipes() {
    }

    public static void buildRecipes(RecipeOutput output) {
        for (Wood wood : WOODS) {
            Item planks = item(wood.name() + "_planks");
            Item log = item(wood.log());
            Item strippedLog = item("stripped_" + wood.log());

            // Everything that counts as "a log" for this wood: log, stripped log, and wood / stripped wood if it has them
            Ingredient anyLog;
            if (wood.wood() != null) {
                Item woodBlock = item(wood.wood());
                Item strippedWood = item("stripped_" + wood.wood());
                anyLog = Ingredient.of(log, woodBlock, strippedLog, strippedWood);

                // Wood -> stripped wood
                sawing(Ingredient.of(woodBlock), strippedWood, 1)
                        .save(output, "stripped_" + wood.wood() + "_from_sawmill");
            } else {
                anyLog = Ingredient.of(log, strippedLog);
            }

            // Any log -> planks
            sawing(anyLog, planks, wood.planksPerLog())
                    .save(output, wood.name() + "_planks_from_sawmill");

            // Log -> stripped log
            sawing(Ingredient.of(log), strippedLog, 1)
                    .save(output, "stripped_" + wood.log() + "_from_sawmill");

            // Stripped log -> shelves (vanilla crafts shelves from stripped logs only)
            Item shelf = item(wood.name() + "_shelf");
            sawing(Ingredient.of(strippedLog), shelf, SHELVES_PER_STRIPPED_LOG)
                    .save(output, wood.name() + "_shelf_from_sawmill");

            // Planks -> stairs, slabs, fences, ...    and    any log -> the same, with the planks multiplier
            for (Variant variant : VARIANTS) {
                String id = wood.name() + variant.suffix();
                Item result = item(id);
                sawing(Ingredient.of(planks), result, variant.count())
                        .save(output, id + "_from_sawmill");
                sawing(anyLog, result, variant.count() * wood.planksPerLog())
                        .save(output, id + "_from_log_sawmill");
            }
        }
    }

    // Looks up a vanilla item by name and fails loudly if it doesn't exist in this version
    private static Item item(String name) {
        Identifier id = Identifier.withDefaultNamespace(name);
        Item item = BuiltInRegistries.ITEM.getValue(id);
        if (item == Items.AIR) {
            throw new IllegalStateException("Sawmill datagen: no item called " + id + " in this Minecraft version");
        }
        return item;
    }
}
