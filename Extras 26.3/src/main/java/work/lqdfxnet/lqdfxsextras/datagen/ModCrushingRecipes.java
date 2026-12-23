package work.lqdfxnet.lqdfxsextras.datagen;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import work.lqdfxnet.lqdfxsextras.block.ModBlocks;
import work.lqdfxnet.lqdfxsextras.item.ModItems;

import static work.lqdfxnet.lqdfxsextras.datagen.StoneCrushingRecipeBuilder.crushing;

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

        // Ores that drop 1 unit of their corresponding material
        oreCommonStatic(output, Items.COAL_ORE,     Items.COAL,    2, 0.20F, "coal_ore_crushing");
        oreCommonStatic(output, Items.DIAMOND_ORE,  Items.DIAMOND, 2, 0.10F, "diamond_ore_crushing");
        oreCommonStatic(output, Items.EMERALD_ORE,  Items.EMERALD, 2, 0.15F, "emerald_ore_crushing");

        oreCommonStatic(output, Items.DEEPSLATE_COAL_ORE, Items.COAL, 3, 0.20F, "deepslate_coal_ore_crushing");
        oreCommonStatic(output, Items.DEEPSLATE_DIAMOND_ORE,  Items.DIAMOND, 3, 0.10F, "deepslate_diamond_ore_crushing");
        oreCommonStatic(output, Items.DEEPSLATE_EMERALD_ORE,  Items.EMERALD, 3, 0.15F, "deepslate_emerald_ore_crushing");

        oreNetherStatic(output, ModBlocks.NETHER_COAL_ORE.asItem(), Items.COAL, 3, 0.20F, "nether_coal_ore_crushing");
        oreNetherStatic(output, ModBlocks.NETHER_DIAMOND_ORE.asItem(), Items.DIAMOND, 2, 0.12F, "nether_diamond_ore_crushing");
        oreNetherStatic(output, ModBlocks.NETHER_EMERALD_ORE.asItem(),  Items.EMERALD, 3, 0.17F, "nether_emerald_ore_crushing");
        oreNetherStatic(output, Items.NETHER_QUARTZ_ORE, Items.QUARTZ, 2, 0.15F, "nether_quartz_ore_crushing");

        // Granite Quartz... Kinda special
        //oreGranite(output, Items.GRANITE, Items.DIORITE, 1,0.15F,"granite_ore_crushing");
        oreGranite(output, ModBlocks.GRANITE_QUARTZ_ORE.asItem(), Items.DIORITE, 2,0.15F,"granite_quartz_ore_crushing");
        oreGranite(output, ModBlocks.DEEPSLATE_QUARTZ_ORE.asItem(), Items.COBBLED_DEEPSLATE, 3,0.17F,"deepslate_quartz_ore_crushing");


        // Ores (Deepslate) that drop 1 unit of their raw material
        oreCommonStatic(output, Items.IRON_ORE,  Items.RAW_IRON, 2, 0.20F, "iron_ore_crushing");
        oreCommonStatic(output, Items.DEEPSLATE_IRON_ORE, Items.RAW_IRON, 3, 0.20F, "deepslate_iron_ore_crushing");


        oreCommonStatic(output, Items.GOLD_ORE,  Items.RAW_GOLD, 2, 0.20F, "gold_ore_crushing");
        oreCommonStatic(output, Items.DEEPSLATE_GOLD_ORE,  Items.RAW_GOLD, 3, 0.20F, "deepslate_gold_ore_crushing");

        // Ores that drop multiple units of their corresponding material
        oreCommonMulti(output,  Items.COPPER_ORE, Items.RAW_COPPER, 4,10,4, 0.15F, "copper_ore_crushing");
        oreCommonMulti(output,  Items.DEEPSLATE_COPPER_ORE, Items.RAW_COPPER, 5,12,4, 0.15F, "deepslate_copper_ore_crushing");


        oreCommonMulti(output, Items.LAPIS_ORE, Items.LAPIS_LAZULI, 8, 18, 6, 0.10F, "lapis_ore_crushing");
        oreCommonMulti(output, Items.DEEPSLATE_LAPIS_ORE, Items.LAPIS_LAZULI, 10, 20, 6, 0.10F, "deepslate_lapis_ore_crushing");
        oreNetherMulti(output, ModBlocks.NETHER_LAPIS_ORE.asItem(), Items.LAPIS_LAZULI, 8, 18, 6, 0.10F, "nether_lapis_ore_crushing");

        oreNetherMulti(output, ModBlocks.NETHER_COPPER_ORE.asItem(), Items.COPPER_NUGGET, 4, 12, 7   , 0.15F, "nether_copper_ore_crushing");
        oreNetherMulti(output, Items.NETHER_GOLD_ORE, Items.GOLD_NUGGET, 4, 12, 7, 0.15F, "nether_gold_ore_crushing");
        oreNetherMulti(output, ModBlocks.NETHER_IRON_ORE.asItem(), Items.IRON_NUGGET, 4, 12, 7, 0.20F, "nether_iron_ore_crushing");

        oreCommonMulti(output, Items.REDSTONE_ORE,  Items.REDSTONE,     6, 8, 4, 0.15F, "redstone_ore_crushing");
        oreCommonMulti(output, Items.DEEPSLATE_REDSTONE_ORE,  Items.REDSTONE,     8, 12, 4, 0.15F, "deepslate_redstone_ore_crushing");
        oreNetherMulti(output, ModBlocks.NETHER_REDSTONE_ORE.asItem(), Items.REDSTONE, 8, 10, 4, 0.15F, "nether_redstone_ore_crushing");

        // Raw Ores - Output doubled as dust
        rawOreProcessing(output, Items.RAW_COPPER, ModItems.COPPER_DUST, "raw_copper_ore_crushing");
        rawOreProcessing(output, Items.RAW_IRON, ModItems.IRON_DUST, "raw_iron_ore_crushing");
        rawOreProcessing(output, Items.RAW_GOLD, ModItems.GOLD_DUST, "raw_gold_ore_crushing");

    }

    private static void oreCommonMulti(RecipeOutput output, ItemLike ore, ItemLike oreItem,
                                  int min, int max, int bonusMax, float bonusChance, String name) {
        crushing(Ingredient.of(ore))
                .result(Items.GRAVEL)
                .result(oreItem, min, max)
                .chance(oreItem, 1, bonusMax, bonusChance)
                .chance(Items.FLINT, 0.10F)
                .save(output, name);
    }

    private static void oreCommonStatic(RecipeOutput output, ItemLike ore, ItemLike oreItem,
                                  int count, float bonusChance, String name) {
        crushing(Ingredient.of(ore))
                .result(Items.GRAVEL)
                .result(oreItem, count)
                .chance(oreItem, bonusChance)
                .chance(Items.FLINT, 0.10F)
                .save(output, name);
    }

    private static void oreGranite(RecipeOutput output, ItemLike ore, ItemLike byProduct,
                                   int count, float bonusChance, String name) {
        crushing(Ingredient.of(ore))
                .result(byProduct)
                .result(Items.QUARTZ, count)
                .chance(Items.QUARTZ, bonusChance)
                .save(output, name);
    }

    private static void oreNetherMulti(RecipeOutput output, ItemLike ore, ItemLike oreItem,
                                       int min, int max, int bonusMax, float bonusChance, String name) {
        crushing(Ingredient.of(ore))
                .result(Items.NETHERRACK)
                .result(oreItem, min, max)
                .chance(oreItem, 1, bonusMax, bonusChance)
                .save(output, name);
    }

    private static void oreNetherStatic(RecipeOutput output, ItemLike ore, ItemLike oreItem,
                                        int count, float bonusChance, String name) {
        crushing(Ingredient.of(ore))
                .result(Items.NETHERRACK)
                .result(oreItem, count)
                .chance(oreItem, bonusChance)
                .save(output, name);
    }

    private static void rawOreProcessing(RecipeOutput output, ItemLike ore, ItemLike dust, String name) {
        crushing(Ingredient.of(ore))
                .result(dust, 2)
                .chance(dust, 0.20F)
                .save(output, name);
    }

}