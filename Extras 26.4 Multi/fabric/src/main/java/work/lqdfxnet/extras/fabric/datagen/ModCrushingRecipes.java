package work.lqdfxnet.extras.fabric.datagen;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import work.lqdfxnet.extras.block.ModBlocks;
import work.lqdfxnet.extras.item.ModItems;
import work.lqdfxnet.extras.recipe.custom.CrushingFortune;

import static work.lqdfxnet.extras.fabric.datagen.StoneCrushingRecipeBuilder.crushing;

public final class ModCrushingRecipes {

    private ModCrushingRecipes() {
    }

    public static void buildRecipes(RecipeOutput output) {

        // Cobblestone -> Gravel --> Sand
        crushing(Ingredient.of(Items.COBBLESTONE, Items.MOSSY_COBBLESTONE))
                .result(Items.GRAVEL)
                .chance(Items.FLINT, 0.15F)
                .chance(Items.IRON_NUGGET, 0.02F)
                .chance(Items.COPPER_NUGGET, 0.02F)
                .chance(Items.GOLD_NUGGET, 0.02F)
                .save(output, "cobblestone_crushing");

        crushing(Ingredient.of(Items.GRAVEL))
                .time(100)
                .result(Items.SAND)
                .chance(Items.FLINT, 0.10F)
                .save(output, "gravel_crushing");

        // Ores give their vanilla amount, raised by the Fortune level of the crusher's dimension (see CrushingFortune).
        // That is the whole bonus: everything below crushes into exactly 1 dust, so it doesn't multiply again.

        // Ores that drop 1 unit of their corresponding material
        ore(output, Items.COAL_ORE, Items.GRAVEL, Items.COAL, 1, 1, CrushingFortune.ORE_DROPS, "coal_ore_crushing");
        ore(output, Items.DIAMOND_ORE, Items.GRAVEL, Items.DIAMOND, 1, 1, CrushingFortune.ORE_DROPS, "diamond_ore_crushing");
        ore(output, Items.EMERALD_ORE, Items.GRAVEL, Items.EMERALD, 1, 1, CrushingFortune.ORE_DROPS, "emerald_ore_crushing");

        ore(output, Items.DEEPSLATE_COAL_ORE, Items.GRAVEL, Items.COAL, 1, 1, CrushingFortune.ORE_DROPS, "deepslate_coal_ore_crushing");
        ore(output, Items.DEEPSLATE_DIAMOND_ORE, Items.GRAVEL, Items.DIAMOND, 1, 1, CrushingFortune.ORE_DROPS, "deepslate_diamond_ore_crushing");
        ore(output, Items.DEEPSLATE_EMERALD_ORE, Items.GRAVEL, Items.EMERALD, 1, 1, CrushingFortune.ORE_DROPS, "deepslate_emerald_ore_crushing");

        ore(output, Items.NETHER_QUARTZ_ORE, Items.NETHERRACK, Items.QUARTZ, 1, 1, CrushingFortune.ORE_DROPS, "nether_quartz_ore_crushing");

        // Granite Quartz... Kinda special
        ore(output, ModBlocks.GRANITE_QUARTZ_ORE.asItem(), Items.DIORITE, Items.QUARTZ, 1, 1, CrushingFortune.ORE_DROPS, "granite_quartz_ore_crushing");
        ore(output, ModBlocks.DEEPSLATE_QUARTZ_ORE.asItem(), Items.COBBLED_DEEPSLATE, Items.QUARTZ, 1, 1, CrushingFortune.ORE_DROPS, "deepslate_quartz_ore_crushing");


        // Ores (Deepslate) that drop 1 unit of their raw material
        ore(output, Items.IRON_ORE, Items.GRAVEL, Items.RAW_IRON, 1, 1, CrushingFortune.ORE_DROPS, "iron_ore_crushing");
        ore(output, Items.DEEPSLATE_IRON_ORE, Items.GRAVEL, Items.RAW_IRON, 1, 1, CrushingFortune.ORE_DROPS, "deepslate_iron_ore_crushing");


        ore(output, Items.GOLD_ORE, Items.GRAVEL, Items.RAW_GOLD, 1, 1, CrushingFortune.ORE_DROPS, "gold_ore_crushing");
        ore(output, Items.DEEPSLATE_GOLD_ORE, Items.GRAVEL, Items.RAW_GOLD, 1, 1, CrushingFortune.ORE_DROPS, "deepslate_gold_ore_crushing");

        // Ores that drop multiple units of their corresponding material
        ore(output, Items.COPPER_ORE, Items.GRAVEL, Items.RAW_COPPER, 2, 5, CrushingFortune.ORE_DROPS, "copper_ore_crushing");
        ore(output, Items.DEEPSLATE_COPPER_ORE, Items.GRAVEL, Items.RAW_COPPER, 2, 5, CrushingFortune.ORE_DROPS, "deepslate_copper_ore_crushing");


        ore(output, Items.LAPIS_ORE, Items.GRAVEL, Items.LAPIS_LAZULI, 4, 9, CrushingFortune.ORE_DROPS, "lapis_ore_crushing");
        ore(output, Items.DEEPSLATE_LAPIS_ORE, Items.GRAVEL, Items.LAPIS_LAZULI, 4, 9, CrushingFortune.ORE_DROPS, "deepslate_lapis_ore_crushing");

        ore(output, Items.NETHER_GOLD_ORE, Items.NETHERRACK, Items.GOLD_NUGGET, 2, 6, CrushingFortune.ORE_DROPS, "nether_gold_ore_crushing");

        ore(output, Items.REDSTONE_ORE, Items.GRAVEL, Items.REDSTONE, 4, 5, CrushingFortune.UNIFORM_BONUS_COUNT, "redstone_ore_crushing");
        ore(output, Items.DEEPSLATE_REDSTONE_ORE, Items.GRAVEL, Items.REDSTONE, 4, 5, CrushingFortune.UNIFORM_BONUS_COUNT, "deepslate_redstone_ore_crushing");

        // Raw metals and gems -> 1 dust each
        dust(output, Items.RAW_COPPER, ModItems.COPPER_DUST, "raw_copper_ore_crushing");
        dust(output, Items.RAW_IRON, ModItems.IRON_DUST, "raw_iron_ore_crushing");
        dust(output, Items.RAW_GOLD, ModItems.GOLD_DUST, "raw_gold_ore_crushing");
        dust(output, Items.DIAMOND, ModItems.DIAMOND_DUST, "diamond_crushing");
        dust(output, Items.EMERALD, ModItems.EMERALD_DUST, "emerald_crushing");
        dust(output, Items.LAPIS_LAZULI, ModItems.LAPIS_LAZULI_DUST, "lapis_lazuli_crushing");
        dust(output, Items.QUARTZ, ModItems.QUARTZ_DUST, "quartz_crushing");

    }

    // min-max is the amount without Fortune. The overworld stones also have a chance of flint in their gravel.
    private static void ore(RecipeOutput output, ItemLike ore, ItemLike byProduct, ItemLike oreItem,
                            int min, int max, CrushingFortune fortune, String name) {
        StoneCrushingRecipeBuilder builder = crushing(Ingredient.of(ore))
                .result(byProduct)
                .fortune(oreItem, min, max, fortune);
        if (byProduct == Items.GRAVEL) {
            builder.chance(Items.FLINT, 0.10F);
        }
        builder.save(output, name);
    }

    private static void dust(RecipeOutput output, ItemLike item, ItemLike dust, String name) {
        crushing(Ingredient.of(item))
                .result(dust)
                .save(output, name);
    }

}
