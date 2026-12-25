package work.lqdfxnet.extras.dust;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import work.lqdfxnet.extras.Config;
import work.lqdfxnet.extras.recipe.ModCustomRecipes;

/**
 * One tool + any number of the same dust in a crafting grid = the coated tool. The same coating adds up, a different
 * one replaces it. Doesn't match when the uses wouldn't fit, so no dust is wasted.
 */
public class ToolCoatingRecipe extends CustomRecipe {
    public static final ToolCoatingRecipe INSTANCE = new ToolCoatingRecipe();
    public static final MapCodec<ToolCoatingRecipe> CODEC = MapCodec.unit(INSTANCE);
    public static final StreamCodec<RegistryFriendlyByteBuf, ToolCoatingRecipe> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    private static @Nullable ItemStack coat(CraftingInput input) {
        if (!Config.toolCoatings.get()) return null;

        ItemStack tool = null;
        DustType dust = null;
        int dustCount = 0;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) continue;

            DustType stackDust = DustType.of(stack);
            if (stackDust == null) {
                if (tool != null) return null;
                tool = stack;
            } else {
                if (dust != null && dust != stackDust) return null;
                dust = stackDust;
                dustCount++;
            }
        }
        if (tool == null || dust == null || dust.coating == null || !dust.coating.canCoat(tool)) return null;

        int usesPerDust = Config.coatingUses.get();
        ToolCoating current = ToolCoating.get(tool);
        int uses = usesPerDust * dustCount;
        if (current != null && current.type() == dust.coating) uses += current.uses();
        if (uses > usesPerDust * ToolCoating.MAX_DUST) return null;

        ItemStack result = tool.copyWithCount(1);
        result.set(DustData.COATING.get(), new ToolCoating(dust.coating, uses));
        return result;
    }

    @Override
    public boolean matches(@NonNull CraftingInput input, @NonNull Level level) {
        return coat(input) != null;
    }

    @Override
    public @NonNull ItemStack assemble(@NonNull CraftingInput input) {
        ItemStack result = coat(input);
        return result == null ? ItemStack.EMPTY : result;
    }

    @Override
    public @NonNull RecipeSerializer<ToolCoatingRecipe> getSerializer() {
        return ModCustomRecipes.TOOL_COATING_SERIALIZER.get();
    }
}
