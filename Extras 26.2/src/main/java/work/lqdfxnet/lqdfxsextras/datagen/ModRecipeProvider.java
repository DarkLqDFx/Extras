package work.lqdfxnet.lqdfxsextras.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.lqdfxsextras.block.ModBlocks;
import work.lqdfxnet.lqdfxsextras.item.ModItems;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends RecipeProvider {

    public ModRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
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

        shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.STONE_CRUSHER_BLOCK.get())
                .pattern(" f ")
                .pattern("cGc")
                .pattern("ccc")
                .define('f', Tags.Items.FENCES_WOODEN)
                .define('c', Blocks.COBBLESTONE)
                .define('G', Blocks.GRINDSTONE)
                .unlockedBy("has_stone", has(Blocks.STONE))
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

        oreSmelting(List.of(ModItems.QUARTZ_DUST),  RecipeCategory.MISC, CookingBookCategory.MISC, Items.QUARTZ, 0.02F, 200, "quartz");
        oreBlasting(List.of(ModItems.QUARTZ_DUST), RecipeCategory.MISC, CookingBookCategory.MISC, Items.QUARTZ, 0.02F, 100, "quartz");

    }

    public static class Runner extends RecipeProvider.Runner {
        public Runner(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> registries) {
            super(packOutput, registries);
        }

        @Override
        protected @NonNull RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
            return new ModRecipeProvider(registries, output);
        }

        @Override
        public @NonNull String getName() {
            return "lqdfxsextras";
        }
    }

}