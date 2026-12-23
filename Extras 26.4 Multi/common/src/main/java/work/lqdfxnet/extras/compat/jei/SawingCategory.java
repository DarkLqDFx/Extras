package work.lqdfxnet.extras.compat.jei;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.extras.block.ModBlocks;
import work.lqdfxnet.extras.recipe.custom.SawMillRecipe;

/**
 * Sawmill page - same layout as JEI's own Stonecutter page:  [input]  ===>  [ output ]
 */
public class SawingCategory extends AbstractRecipeCategory<RecipeHolder<SawMillRecipe>> {
    private static final int WIDTH = 82;
    private static final int HEIGHT = 34;

    public SawingCategory(IGuiHelper guiHelper) {
        super(
                LqdfxsExtrasJeiPlugin.SAWING.get(),
                Component.translatable("jei.lqdfxsextras.sawing"),
                guiHelper.createDrawableItemLike(ModBlocks.SAWMILL.asBlock()),
                WIDTH,
                HEIGHT
        );
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<SawMillRecipe> holder, @NonNull IFocusGroup focuses) {
        SawMillRecipe recipe = holder.value();

        builder.addInputSlot(1, 9)
                .setStandardSlotBackground()
                .add(recipe.ingredient());

        builder.addOutputSlot(61, 9)
                .setOutputSlotBackground()
                .add(recipe.result());

        builder.addInvisibleIngredients(RecipeIngredientRole.CRAFTING_STATION)
                .add(ModBlocks.SAWMILL.asBlock());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, @NonNull RecipeHolder<SawMillRecipe> holder, @NonNull IFocusGroup focuses) {
        builder.addRecipeArrowWidget()
                .setPosition(26, 9);
    }
}
