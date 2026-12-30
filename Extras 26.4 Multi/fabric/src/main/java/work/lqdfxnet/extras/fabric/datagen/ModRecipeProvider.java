package work.lqdfxnet.extras.fabric.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.CustomCraftingRecipeBuilder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.SmithingTransformRecipeBuilder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.DyeRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.block.Blocks;
import work.lqdfxnet.extras.Lqdfxsextras;
import work.lqdfxnet.extras.block.ModBlocks;
import work.lqdfxnet.extras.item.ModItems;
import work.lqdfxnet.extras.recipe.custom.BackpackUpgradeRecipe;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends FabricRecipeProvider {

    // c:fences/wooden, shared by NeoForge and Fabric
    private static final TagKey<Item> WOODEN_FENCES = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "fences/wooden"));

    public ModRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
        return new Recipes(recipes, advancements);
    }

    // Keep the ids as they are. Fabric would move recipes with a vanilla result from minecraft: to lqdfxsextras:
    @Override
    protected Identifier getRecipeIdentifier(Identifier identifier) {
        return identifier;
    }

    @Override
    public String getName() {
        return "Recipes";
    }

    private static class Recipes extends RecipeProvider {

        private Recipes(BootstrapContext<Recipe<?>> recipeOutput, BootstrapContext<Advancement> advancementOutput) {
            super(recipeOutput, advancementOutput);
        }

        @Override
        public void buildRecipes() {

            shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.DUCT_BLOCK.asBlock(), 4)
                    .pattern("   ")
                    .pattern("ipi")
                    .pattern(" i ")
                    .define('i', Items.IRON_INGOT)
                    .define('p', ItemTags.PLANKS)
                    .unlockedBy("has_iron", has(Items.IRON_INGOT))
                    .save(output);

            // Filtered Hopper: glass window, comparator "brain", iron body
            shaped(RecipeCategory.REDSTONE, ModBlocks.FILTERED_HOPPER.asBlock())
                    .pattern(" g ")
                    .pattern("ici")
                    .pattern(" i ")
                    .define('g', Blocks.GLASS)
                    .define('c', Items.COMPARATOR)
                    .define('i', Items.IRON_INGOT)
                    .unlockedBy("has_duct", has(ModBlocks.DUCT_BLOCK.asBlock()))
                    .save(output);

            shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.STONE_CRUSHER_BLOCK.asBlock())
                    .pattern(" f ")
                    .pattern("cGc")
                    .pattern("ccc")
                    .define('f', WOODEN_FENCES)
                    .define('c', Blocks.COBBLESTONE)
                    .define('G', Blocks.GRINDSTONE)
                    .unlockedBy("has_stone", has(Blocks.STONE))
                    .save(output);

            // Backpack: a chest wrapped in wool and leather, with gold for the buckles
            shaped(RecipeCategory.DECORATIONS, ModBlocks.BACKPACK.asBlock())
                    .pattern("lgl")
                    .pattern("wcw")
                    .pattern("lgl")
                    .define('l', Items.LEATHER)
                    .define('g', Items.GOLD_INGOT)
                    .define('w', ItemTags.WOOL)
                    .define('c', Blocks.CHEST)
                    .unlockedBy("has_leather", has(Items.LEATHER))
                    .save(output);

            // Ender Pack: the same with an ender chest. Made from scratch, so nobody loses what's in a backpack
            shaped(RecipeCategory.DECORATIONS, ModBlocks.ENDER_PACK.asBlock())
                    .pattern("lil")
                    .pattern("wew")
                    .pattern("lil")
                    .define('l', Items.LEATHER)
                    .define('i', Items.IRON_INGOT)
                    .define('w', ItemTags.WOOL)
                    .define('e', Blocks.ENDER_CHEST)
                    .unlockedBy("has_ender_chest", has(Blocks.ENDER_CHEST))
                    .save(output);

            // Dyes like leather armor, so dyes can be mixed. The contents stay inside
            Item backpack = ModBlocks.BACKPACK.asItem();
            Item upgradedBackpack = ModBlocks.UPGRADED_BACKPACK.asItem();
            for (Item item : List.of(backpack, upgradedBackpack)) {
                CustomCraftingRecipeBuilder.customCrafting(RecipeCategory.MISC, (commonInfo, bookInfo) ->
                                new DyeRecipe(commonInfo, bookInfo, Ingredient.of(item), tag(ItemTags.DYES), new ItemStackTemplate(item)))
                        .unlockedBy("has_backpack", has(item))
                        .save(output, BuiltInRegistries.ITEM.getKey(item).withSuffix("_dyed").toString());
            }

            // Upgraded backpack: 4 shulker shells around a backpack, which keeps its contents and colour
            CustomCraftingRecipeBuilder.customCrafting(RecipeCategory.DECORATIONS, (commonInfo, bookInfo) ->
                            new BackpackUpgradeRecipe(commonInfo, bookInfo, ShapedRecipePattern.of(
                                    Map.of('s', Ingredient.of(Items.SHULKER_SHELL), 'b', Ingredient.of(backpack)),
                                    " s ",
                                    "sbs",
                                    " s "), new ItemStackTemplate(upgradedBackpack)))
                    .unlockedBy("has_shulker_shell", has(Items.SHULKER_SHELL))
                    .save(output, Lqdfxsextras.id("upgraded_backpack").toString());

            // Sawmill: same shape as the vanilla stonecutter, with planks instead of stone
            shaped(RecipeCategory.DECORATIONS, ModBlocks.SAWMILL.asBlock())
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
                    .unlockedBy("has_wither_skeleton_skull", has(ModItems.WITHER_SKELETON_FRAGMENTED_SKULL))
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

            // Magnets: an iron horseshoe with redstone and lapis dust on its poles, then each tier upgrades the one below it
            shaped(RecipeCategory.TOOLS, ModItems.MAGNET_TIER_1)
                    .pattern("iir")
                    .pattern("i  ")
                    .pattern("iil")
                    .define('i', Items.IRON_INGOT)
                    .define('r', Items.REDSTONE)
                    .define('l', ModItems.LAPIS_LAZULI_DUST)
                    .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                    .save(output);

            shaped(RecipeCategory.TOOLS, ModItems.MAGNET_TIER_2)
                    .pattern("glg")
                    .pattern("lml")
                    .pattern("glg")
                    .define('g', ModItems.GOLD_DUST)
                    .define('l', ModItems.LAPIS_LAZULI_DUST)
                    .define('m', ModItems.MAGNET_TIER_1)
                    .unlockedBy("has_magnet_tier_1", has(ModItems.MAGNET_TIER_1))
                    .save(output);

            shaped(RecipeCategory.TOOLS, ModItems.MAGNET_TIER_3)
                    .pattern("ded")
                    .pattern("eme")
                    .pattern("ded")
                    .define('d', ModItems.DIAMOND_DUST)
                    .define('e', ModItems.EMERALD_DUST)
                    .define('m', ModItems.MAGNET_TIER_2)
                    .unlockedBy("has_magnet_tier_2", has(ModItems.MAGNET_TIER_2))
                    .save(output);

            // Sledge Hammers and Excavators: the vanilla tool shapes, with a storage block in the head
            shaped(RecipeCategory.TOOLS, ModItems.SLEDGE_HAMMER_IRON)
                    .pattern("ibi")
                    .pattern(" s ")
                    .pattern(" s ")
                    .define('i', ItemTags.IRON_TOOL_MATERIALS)
                    .define('b', Blocks.IRON_BLOCK)
                    .define('s', Items.STICK)
                    .unlockedBy("has_iron_ingot", has(ItemTags.IRON_TOOL_MATERIALS))
                    .save(output);

            shaped(RecipeCategory.TOOLS, ModItems.SLEDGE_HAMMER_DIAMOND)
                    .pattern("ibi")
                    .pattern(" s ")
                    .pattern(" s ")
                    .define('i', ItemTags.DIAMOND_TOOL_MATERIALS)
                    .define('b', Blocks.DIAMOND_BLOCK)
                    .define('s', Items.STICK)
                    .unlockedBy("has_diamond", has(ItemTags.DIAMOND_TOOL_MATERIALS))
                    .save(output);

            shaped(RecipeCategory.TOOLS, ModItems.EXCAVATOR_IRON)
                    .pattern("b")
                    .pattern("s")
                    .pattern("s")
                    .define('b', Blocks.IRON_BLOCK)
                    .define('s', Items.STICK)
                    .unlockedBy("has_iron_ingot", has(ItemTags.IRON_TOOL_MATERIALS))
                    .save(output);

            shaped(RecipeCategory.TOOLS, ModItems.EXCAVATOR_DIAMOND)
                    .pattern("b")
                    .pattern("s")
                    .pattern("s")
                    .define('b', Blocks.DIAMOND_BLOCK)
                    .define('s', Items.STICK)
                    .unlockedBy("has_diamond", has(ItemTags.DIAMOND_TOOL_MATERIALS))
                    .save(output);

            netheriteUpgrade(ModItems.SLEDGE_HAMMER_DIAMOND.asItem(), ModItems.SLEDGE_HAMMER_NETHERITE.asItem());
            netheriteUpgrade(ModItems.EXCAVATOR_DIAMOND.asItem(), ModItems.EXCAVATOR_NETHERITE.asItem());

            shaped(RecipeCategory.MISC, ModBlocks.GRASS_CARPET)
                    .pattern("sss")
                    .define('s', Items.SHORT_GRASS)
                    .unlockedBy("has_short_grass", has(Items.SHORT_GRASS))


                    .save(output);


            // SLEEPING BAGS: three matching wool vertical. Any bag + a dye recolors it (like vanilla beds).
            List<Item> bagItems = ModBlocks.SLEEPING_BAGS.values().stream().map(bag -> bag.asItem()).toList();
            for (DyeColor color : DyeColor.values()) {
                shaped(RecipeCategory.DECORATIONS, ModBlocks.SLEEPING_BAGS.get(color))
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

        // Same as netheriteSmithing, which would save the recipe under minecraft:
        private void netheriteUpgrade(Item base, Item result) {
            SmithingTransformRecipeBuilder.smithing(Ingredient.of(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE), Ingredient.of(base),
                            tag(ItemTags.NETHERITE_TOOL_MATERIALS), RecipeCategory.TOOLS, result)
                    .unlocks("has_netherite_ingot", has(ItemTags.NETHERITE_TOOL_MATERIALS))
                    .save(output, ResourceKey.create(Registries.RECIPE, Lqdfxsextras.id(getItemName(result) + "_smithing")));
        }
    }
}
