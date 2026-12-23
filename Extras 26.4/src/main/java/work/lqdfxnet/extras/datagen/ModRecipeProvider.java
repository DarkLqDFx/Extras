package work.lqdfxnet.extras.datagen;

import net.minecraft.advancements.Advancement;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;
import work.lqdfxnet.extras.block.ModBlocks;
import work.lqdfxnet.extras.item.ModItems;

import java.util.List;

public class ModRecipeProvider extends RecipeProvider {

    // 26.3: recipes are a datapack registry. The provider gets bootstrap contexts for recipes + their advancements
    // and is hooked up in ModDataGen via event.recipe(ModRecipeProvider::new). RecipeProvider.Runner was removed.
    public ModRecipeProvider(BootstrapContext<Recipe<?>> recipeOutput, BootstrapContext<Advancement> advancementOutput) {
        super(recipeOutput, advancementOutput);
    }


    @Override
    protected void buildRecipes() {

        shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.DUCT_BLOCK.get(), 4)
                .pattern("   ")
                .pattern("ipi")
                .pattern(" i ")
                .define('i', Items.IRON_INGOT)
                .define('p', ItemTags.PLANKS)
                .unlockedBy("has_iron", has(Items.IRON_INGOT))
                .save(output);

        // Filtered Hopper: glass window, comparator "brain", iron body
        shaped(RecipeCategory.REDSTONE, ModBlocks.FILTERED_HOPPER.get())
                .pattern(" g ")
                .pattern("ici")
                .pattern(" i ")
                .define('g', Blocks.GLASS)
                .define('c', Items.COMPARATOR)
                .define('i', Items.IRON_INGOT)
                .unlockedBy("has_duct", has(ModBlocks.DUCT_BLOCK.get()))
                .save(output);

        shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.STONE_CRUSHER_BLOCK.get())
                .pattern(" f ")
                .pattern("cGc")
                .pattern("ccc")
                .define('f', Tags.BlockItems.FENCES_WOODEN.item())
                .define('c', Blocks.COBBLESTONE)
                .define('G', Blocks.GRINDSTONE)
                .unlockedBy("has_stone", has(Blocks.STONE))
                .save(output);

        // Sawmill: same shape as the vanilla stonecutter, with planks instead of stone
        shaped(RecipeCategory.DECORATIONS, ModBlocks.SAWMILL.get())
                .pattern(" i ")
                .pattern("ppp")
                .define('i', Items.IRON_INGOT)
                .define('p', ItemTags.PLANKS)
                .unlockedBy("has_planks", has(ItemTags.PLANKS))
                .save(output);

        shaped(RecipeCategory.MISC, Items.WITHER_SKELETON_SKULL)
                .pattern("fff")
                .pattern("fff")
                .pattern("fff")
                .define('f', ModItems.WITHER_SKELETON_FRAGMENTED_SKULL)
                .unlockedBy("has_wither_skeleton_skull", has((ItemLike) ModItems.WITHER_SKELETON_FRAGMENTED_SKULL))
                .save(output);

        shaped(RecipeCategory.MISC, ModItems.TROWEL_ITEM)
                .pattern("s  ")
                .pattern(" ii")
                .define('i', Items.IRON_INGOT)
                .define('s', Items.STICK)
                .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                .save(output);

        shaped(RecipeCategory.MISC, ModItems.CHISEL_ITEM)
                .pattern(" i ")
                .pattern("s  ")
                .define('i', Items.IRON_INGOT)
                .define('s', Items.STICK)
                .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                .save(output);

        shaped(RecipeCategory.MISC, ModBlocks.GRASS_CARPET)
                .pattern("sss")
                .define('s', Items.SHORT_GRASS)
                .unlockedBy("has_short_grass", has(Items.SHORT_GRASS))


                .save(output);


        // SLEEPING BAGS: three matching wool over three leather. Any bag + a dye recolors it (like vanilla beds).
        List<Item> bagItems = ModBlocks.SLEEPING_BAGS.values().stream().map(bag -> bag.get().asItem()).toList();
        for (DyeColor color : DyeColor.values()) {
            shaped(RecipeCategory.DECORATIONS, ModBlocks.SLEEPING_BAGS.get(color).get())
                    .pattern("w")
                    .pattern("w")
                    .pattern("w")
                    .define('w', Blocks.WOOL.pick(color))
                    .group("sleeping_bag")
                    .unlockedBy("has_wool", has(Blocks.WOOL.pick(color)))
                    .save(output);
        }
        colorItemWithDye(Items.DYE.asList(), bagItems, "sleeping_bag_dye", RecipeCategory.DECORATIONS);

        // SMELTING RECIPES
        oreSmelting(List.of(ModItems.COPPER_DUST), RecipeCategory.MISC, CookingBookCategory.MISC, Items.COPPER_INGOT, 0.7F, 200, "copper_ingot");
        oreBlasting(List.of(ModItems.COPPER_DUST), RecipeCategory.MISC, CookingBookCategory.MISC, Items.COPPER_INGOT, 0.7F, 100, "copper_ingot");

        oreSmelting(List.of(ModItems.DIAMOND_DUST), RecipeCategory.MISC, CookingBookCategory.MISC, Items.DIAMOND, 1.0F, 200, "diamond");
        oreBlasting(List.of(ModItems.DIAMOND_DUST), RecipeCategory.MISC, CookingBookCategory.MISC, Items.DIAMOND, 1.0F, 100, "diamond");

        oreSmelting(List.of(ModItems.EMERALD_DUST), RecipeCategory.MISC, CookingBookCategory.MISC, Items.EMERALD, 1.0F, 200, "emerald");
        oreBlasting(List.of(ModItems.EMERALD_DUST), RecipeCategory.MISC, CookingBookCategory.MISC, Items.EMERALD, 1.0F, 100, "emerald");

        oreSmelting(List.of(ModItems.GOLD_DUST), RecipeCategory.MISC, CookingBookCategory.MISC, Items.GOLD_INGOT, 1.0F, 200, "gold_ingot");
        oreBlasting(List.of(ModItems.GOLD_DUST), RecipeCategory.MISC, CookingBookCategory.MISC, Items.GOLD_INGOT, 1.0F, 100, "gold_ingot");

        oreSmelting(List.of(ModItems.IRON_DUST), RecipeCategory.MISC, CookingBookCategory.MISC, Items.IRON_INGOT, 0.7F, 200, "iron_ingot");
        oreBlasting(List.of(ModItems.IRON_DUST), RecipeCategory.MISC, CookingBookCategory.MISC, Items.IRON_INGOT, 0.7F, 100, "iron_ingot");

        oreSmelting(List.of(ModItems.LAPIS_LAZULI_DUST), RecipeCategory.MISC, CookingBookCategory.MISC, Items.LAPIS_LAZULI, 0.2F, 200, "lapis_lazuli");
        oreBlasting(List.of(ModItems.LAPIS_LAZULI_DUST), RecipeCategory.MISC, CookingBookCategory.MISC, Items.LAPIS_LAZULI, 0.2F, 100, "lapis_lazuli");

        oreSmelting(List.of(ModItems.QUARTZ_DUST), RecipeCategory.MISC, CookingBookCategory.MISC, Items.QUARTZ, 0.02F, 200, "quartz");
        oreBlasting(List.of(ModItems.QUARTZ_DUST), RecipeCategory.MISC, CookingBookCategory.MISC, Items.QUARTZ, 0.02F, 100, "quartz");

        // STONE CRUSHER RECIPES (see ModCrushingRecipes)
        ModCrushingRecipes.buildRecipes(output);

        // SAWMILL RECIPES (see ModSawingRecipes)
        ModSawingRecipes.buildRecipes(output);

    }
}
