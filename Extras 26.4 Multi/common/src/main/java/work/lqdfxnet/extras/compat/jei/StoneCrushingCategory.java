package work.lqdfxnet.extras.compat.jei;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.placement.VerticalAlignment;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.extras.block.ModBlocks;
import work.lqdfxnet.extras.recipe.custom.CrushingFortune;
import work.lqdfxnet.extras.recipe.custom.CrushingResult;
import work.lqdfxnet.extras.recipe.custom.StoneCrushingRecipe;

import java.util.ArrayList;
import java.util.List;

/*
 * Stone Crusher page. Laid out like the machine:
 *
 *   [input]            [o][o][o][o]
 *            ===>      [o][o][o][o]
 *   (flame)   10s      [o][o][o][o]
 *
 * Outputs fill the 4 x 3 grid in the order they're listed in the recipe (max 12, same as the machine).
 * Ranged outputs (min...max) cycle through every count; tooltips show the amount and the chance.
 * Outputs with Fortune show the Overworld and the Nether amount instead.
 */
public class StoneCrushingCategory extends AbstractRecipeCategory<RecipeHolder<StoneCrushingRecipe>> {
    private static final int WIDTH = 128;
    private static final int HEIGHT = 54;

    private static final int OUTPUT_X = 57;
    private static final int OUTPUT_COLUMNS = 4;
    private static final int OUTPUT_ROWS = 3;
    private static final int SLOT_SIZE = 18;

    private static final int TEXT_COLOR = 0xFF808080;   // ARGB - alpha is required

    public StoneCrushingCategory(IGuiHelper guiHelper) {
        super(
                LqdfxsExtrasJeiPlugin.STONE_CRUSHING.get(),
                Component.translatable("jei.lqdfxsextras.stone_crushing"),
                guiHelper.createDrawableItemLike(ModBlocks.STONE_CRUSHER_BLOCK.asBlock()),
                WIDTH,
                HEIGHT
        );
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<StoneCrushingRecipe> holder, @NonNull IFocusGroup focuses) {
        StoneCrushingRecipe recipe = holder.value();

        builder.addInputSlot(1, 1)
                .setStandardSlotBackground()
                .add(recipe.ingredient());

        List<CrushingResult> results = recipe.results();
        int shown = Math.min(results.size(), OUTPUT_COLUMNS * OUTPUT_ROWS);
        for (int i = 0; i < shown; i++) {
            CrushingResult result = results.get(i);
            int x = OUTPUT_X + (i % OUTPUT_COLUMNS) * SLOT_SIZE;
            int y = 1 + (i / OUTPUT_COLUMNS) * SLOT_SIZE;

            builder.addOutputSlot(x, y)
                    .setStandardSlotBackground()
                    .addItemStacks(stacksFor(result))
                    .addRichTooltipCallback((slotView, tooltip) -> {
                        if (result.fortune() != CrushingFortune.NONE) {
                            tooltip.add(fortuneAmount("jei.lqdfxsextras.stone_crushing.fortune", result,
                                    CrushingFortune.defaultLevel()).withStyle(ChatFormatting.GRAY));
                            tooltip.add(fortuneAmount("jei.lqdfxsextras.stone_crushing.fortune_nether", result,
                                    CrushingFortune.netherLevel()).withStyle(ChatFormatting.RED));
                        } else if (result.min() != result.max()) {
                            tooltip.add(Component.translatable("jei.lqdfxsextras.stone_crushing.amount",
                                    result.min(), result.max()).withStyle(ChatFormatting.GRAY));
                        }
                        if (result.chance() < 1f) {
                            tooltip.add(Component.translatable("jei.lqdfxsextras.stone_crushing.chance",
                                    formatChance(result.chance())).withStyle(ChatFormatting.GOLD));
                        }
                    });
        }

        // Lets players look up "what is the Stone Crusher used for" from the block itself.
        builder.addInvisibleIngredients(RecipeIngredientRole.CRAFTING_STATION)
                .add(ModBlocks.STONE_CRUSHER_BLOCK.asBlock());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<StoneCrushingRecipe> holder, @NonNull IFocusGroup focuses) {
        int time = holder.value().processingTime();

        builder.addAnimatedRecipeArrowWidget(time)
                .setPosition(24, 18);

        // The crusher burns furnace fuel; 300 ticks is the speed JEI uses for its own furnace flame.
        builder.addAnimatedRecipeFlameWidget(300)
                .setPosition(2, 22);

        Component seconds = Component.translatable("gui.jei.category.smelting.time.seconds", formatSeconds(time));
        builder.addText(seconds, 32, 10)
                .setPosition(20, 0, 32, HEIGHT, HorizontalAlignment.CENTER, VerticalAlignment.BOTTOM)
                .setTextAlignment(HorizontalAlignment.CENTER)
                .setColor(TEXT_COLOR);
    }

    /** One stack per possible count (min...max), so a ranged result cycles through every amount it can drop.
     *  Fortune results cycle through the Overworld amounts; the tooltip has the Nether ones. */
    private static List<ItemStack> stacksFor(CrushingResult result) {
        List<ItemStack> stacks = new ArrayList<>();
        for (int count = result.min(); count <= result.maxCount(CrushingFortune.defaultLevel()); count++) {
            stacks.add(new ItemStack(result.item(), count));
        }
        return stacks;
    }

    /** "Overworld (Fortune I): 1-2" */
    private static MutableComponent fortuneAmount(String key, CrushingResult result, int fortuneLevel) {
        return Component.translatable(key, Component.translatable("enchantment.level." + fortuneLevel),
                result.min(), result.maxCount(fortuneLevel));
    }

    /** 0.15 -> "15", 0.025 -> "2.5" */
    private static String formatChance(float chance) {
        float percent = chance * 100f;
        return percent == Math.round(percent)
                ? Integer.toString(Math.round(percent))
                : String.format("%.1f", percent);
    }

    /** 200 ticks -> "10", 100 -> "5", 30 -> "1.5" */
    private static String formatSeconds(int ticks) {
        return ticks % 20 == 0
                ? Integer.toString(ticks / 20)
                : String.format("%.1f", ticks / 20f);
    }
}
