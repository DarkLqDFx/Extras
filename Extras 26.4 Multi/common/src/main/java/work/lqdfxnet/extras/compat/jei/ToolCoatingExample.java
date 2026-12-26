package work.lqdfxnet.extras.compat.jei;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.ingredient.ICraftingGridHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.ICraftingCategoryExtension;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.extras.Config;
import work.lqdfxnet.extras.dust.ToolCoating;
import work.lqdfxnet.extras.dust.ToolCoatingRecipe;

import java.util.ArrayList;
import java.util.List;

/*
 * One coating on JEI's crafting page. The real recipe works on any tool, so JEI can't show it: this holds every
 * tool that takes the coating next to its result (same order). It's only ever given to JEI, never registered.
 */
final class ToolCoatingExample extends ToolCoatingRecipe {
    private final List<ItemStack> tools;
    private final ItemStack dust;
    private final int dustCount;
    private final List<ItemStack> coated;

    ToolCoatingExample(List<ItemStack> tools, ItemStack dust, int dustCount, List<ItemStack> coated) {
        this.tools = tools;
        this.dust = dust;
        this.dustCount = dustCount;
        this.coated = coated;
    }

    static final class Extension implements ICraftingCategoryExtension<ToolCoatingExample> {

        @Override
        public void setRecipe(RecipeHolder<ToolCoatingExample> holder, @NonNull IRecipeLayoutBuilder builder,
                              ICraftingGridHelper grid, @NonNull IFocusGroup focuses) {
            ToolCoatingExample recipe = holder.value();

            List<List<ItemStack>> inputs = new ArrayList<>();
            inputs.add(recipe.tools);
            for (int i = 0; i < recipe.dustCount; i++) inputs.add(List.of(recipe.dust));

            // 0 x 0 = shapeless
            List<IRecipeSlotBuilder> slots = grid.createAndSetInputs(builder, inputs, 0, 0);
            IRecipeSlotBuilder output = grid.createAndSetOutputs(builder, recipe.coated);
            output.addRichTooltipCallback((slotView, tooltip) -> tooltip.add(Component.translatable("jei.lqdfxsextras.tool_coating.uses",
                    Config.coatingUses.get(), ToolCoating.MAX_DUST).withStyle(ChatFormatting.GRAY)));

            // The result always shows the same tool as the input
            builder.createFocusLink(slots.getFirst(), output);
        }

        // Only used by the default setRecipe
        @Override
        public @NonNull List<SlotDisplay> getIngredients(@NonNull RecipeHolder<ToolCoatingExample> holder) {
            return List.of();
        }
    }
}
