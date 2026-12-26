package work.lqdfxnet.extras.recipe.custom;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.item.crafting.TransmuteRecipe;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.extras.item.backpack.BackpackItem;
import work.lqdfxnet.extras.recipe.ModCustomRecipes;

/** A shaped recipe where the result keeps the contents, colour and name of the backpack that went in. */
public class BackpackUpgradeRecipe extends ShapedRecipe {

    public static final MapCodec<BackpackUpgradeRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Recipe.CommonInfo.MAP_CODEC.forGetter(recipe -> recipe.info),
            CraftingRecipe.CraftingBookInfo.MAP_CODEC.forGetter(recipe -> recipe.book),
            ShapedRecipePattern.MAP_CODEC.forGetter(recipe -> recipe.shape),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(recipe -> recipe.upgraded)
    ).apply(instance, BackpackUpgradeRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, BackpackUpgradeRecipe> STREAM_CODEC = StreamCodec.composite(
            Recipe.CommonInfo.STREAM_CODEC, recipe -> recipe.info,
            CraftingRecipe.CraftingBookInfo.STREAM_CODEC, recipe -> recipe.book,
            ShapedRecipePattern.STREAM_CODEC, recipe -> recipe.shape,
            ItemStackTemplate.STREAM_CODEC, recipe -> recipe.upgraded,
            BackpackUpgradeRecipe::new);

    // Vanilla keeps its own copies of these private
    private final Recipe.CommonInfo info;
    private final CraftingRecipe.CraftingBookInfo book;
    private final ShapedRecipePattern shape;
    private final ItemStackTemplate upgraded;

    public BackpackUpgradeRecipe(Recipe.CommonInfo info, CraftingRecipe.CraftingBookInfo book, ShapedRecipePattern pattern, ItemStackTemplate upgraded) {
        super(info, book, pattern, upgraded);
        this.info = info;
        this.book = book;
        this.shape = pattern;
        this.upgraded = upgraded;
    }

    @Override
    public @NonNull ItemStack assemble(CraftingInput input) {
        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack stack = input.getItem(slot);
            if (stack.getItem() instanceof BackpackItem) return TransmuteRecipe.createWithOriginalComponents(this.upgraded, stack);
        }
        return super.assemble(input);
    }

    @Override
    @SuppressWarnings("unchecked")
    public @NonNull RecipeSerializer<ShapedRecipe> getSerializer() {
        return (RecipeSerializer<ShapedRecipe>) (RecipeSerializer<?>) ModCustomRecipes.BACKPACK_UPGRADE_SERIALIZER.get();
    }
}
