package work.lqdfxnet.extras.compat.jei;

import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.vanilla.IJeiAnvilRecipe;
import mezz.jei.api.recipe.vanilla.IVanillaRecipeFactory;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import work.lqdfxnet.extras.Config;
import work.lqdfxnet.extras.Lqdfxsextras;
import work.lqdfxnet.extras.dust.DustAnvil;
import work.lqdfxnet.extras.dust.DustType;
import work.lqdfxnet.extras.dust.ToolCoating;
import work.lqdfxnet.extras.dust.ToolCoatingRecipe;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

/*
 * The dust recipes for JEI. They only exist as code (DustAnvil and ToolCoatingRecipe), so the examples here are
 * made by running that same code on sample items. New numbers in DustType show up by themselves, and anything
 * turned off in the config gives no result, so it isn't listed.
 *
 * Each recipe cycles through every item it works on, modded ones included.
 *
 * One object is one version of the recipes. A server's config reaches the client after JEI has started, and the
 * config can change while playing, so the plugin then swaps in a new version.
 */
final class DustRecipes {

    /** The config options the recipes depend on. */
    record Settings(boolean infusing, boolean repairs, boolean coatings, int coatingUses) {
        static Settings current() {
            return new Settings(Config.dustInfusing.get(), Config.dustRepairs.get(), Config.toolCoatings.get(), Config.coatingUses.get());
        }
    }

    final Settings settings = Settings.current();
    private final int version;
    private final List<IJeiAnvilRecipe> anvil;
    private final List<RecipeHolder<CraftingRecipe>> coatings;

    DustRecipes(IVanillaRecipeFactory factory, HolderLookup.Provider registries, int version) {
        this.version = version;
        this.anvil = makeAnvil(factory, registries);
        this.coatings = makeCoatings();
    }

    void register(IRecipeRegistration registration) {
        registration.addRecipes(RecipeTypes.ANVIL, anvil);
        registration.addRecipes(RecipeTypes.CRAFTING, coatings);
    }

    /** JEI can't remove recipes once it's running, only hide them. */
    void replace(DustRecipes old, IRecipeManager manager) {
        manager.hideRecipes(RecipeTypes.ANVIL, old.anvil);
        manager.hideRecipes(RecipeTypes.CRAFTING, old.coatings);
        manager.addRecipes(RecipeTypes.ANVIL, anvil);
        manager.addRecipes(RecipeTypes.CRAFTING, coatings);
    }

    /** JEI works out the XP levels itself, by putting the items in an anvil. */
    private static List<IJeiAnvilRecipe> makeAnvil(IVanillaRecipeFactory factory, HolderLookup.Provider registries) {
        List<IJeiAnvilRecipe> recipes = new ArrayList<>();
        var enchantments = registries.lookupOrThrow(Registries.ENCHANTMENT);

        for (DustType dust : DustType.values()) {
            for (ResourceKey<Enchantment> key : dust.raises) {
                Holder<Enchantment> enchantment = enchantments.get(key).orElse(null);
                if (enchantment == null) continue;

                for (int level = 1; level < enchantment.value().getMaxLevel(); level++) {
                    int newLevel = level + 1;
                    List<ItemStack> items = new ArrayList<>();
                    for (ItemStack stack : items(stack -> enchantment.value().canEnchant(stack))) {
                        EnchantmentHelper.updateEnchantments(stack, builder -> builder.set(enchantment, newLevel - 1));
                        items.add(stack);
                    }
                    addAnvil(recipes, factory, registries, dust, key.identifier().getPath() + "_" + newLevel, items, dust.dustPerLevel * newLevel);
                }
            }

            if (dust.grant != null) {
                addAnvil(recipes, factory, registries, dust, dust.grant.enchantment().identifier().getPath(),
                        items(stack -> true), dust.grant.dust());
            }
            if (dust == DustType.LAPIS) {
                addAnvil(recipes, factory, registries, dust, "prime", items(stack -> true), DustType.LAPIS_PER_PRIME);
            }
            if (dust.hasRepairs()) {
                List<ItemStack> damaged = items(stack -> stack.isDamageableItem() && dust.isMaterialOf(stack));
                // From 3/4 to 1/2 damaged, like JEI's own repair recipes
                damaged.forEach(stack -> stack.setDamageValue(stack.getMaxDamage() * 3 / 4));
                addAnvil(recipes, factory, registries, dust, "repair", damaged, 1);
            }
        }
        return recipes;
    }

    /** Two recipes per coating: a single dust, and as much as fits on a tool. */
    private List<RecipeHolder<CraftingRecipe>> makeCoatings() {
        List<RecipeHolder<CraftingRecipe>> recipes = new ArrayList<>();
        for (DustType dust : DustType.values()) {
            if (dust.coating == null) continue;

            for (int count : new int[]{1, ToolCoating.MAX_DUST}) {
                List<ItemStack> tools = new ArrayList<>();
                List<ItemStack> coated = new ArrayList<>();
                for (ItemStack tool : items(dust.coating::canCoat)) {
                    ItemStack result = ToolCoatingRecipe.INSTANCE.assemble(grid(tool, dust, count));
                    if (result.isEmpty()) continue;
                    tools.add(tool);
                    coated.add(result);
                }
                if (tools.isEmpty()) continue;

                // Recipes with the same id count as equal, so a new version would stay hidden like the old one
                var id = Lqdfxsextras.id("jei/tool_coating/" + name(dust) + "_" + count + (version == 0 ? "" : "/v" + version));
                recipes.add(new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, id),
                        new ToolCoatingExample(tools, dust.stack(1), count, coated)));
            }
        }
        return recipes;
    }

    // Keeps the items that this much dust does something with
    private static void addAnvil(List<IJeiAnvilRecipe> recipes, IVanillaRecipeFactory factory, HolderLookup.Provider registries,
                                 DustType dust, String name, List<ItemStack> items, int dustCount) {
        ItemStack dustStack = dust.stack(dustCount);
        List<ItemStack> inputs = new ArrayList<>();
        List<ItemStack> outputs = new ArrayList<>();
        for (ItemStack item : items) {
            DustAnvil.Result result = DustAnvil.apply(item, dustStack, null, registries);
            if (result == null) continue;
            inputs.add(item);
            outputs.add(result.output());
        }
        if (inputs.isEmpty()) return;

        recipes.add(factory.createAnvilRecipe(inputs, List.of(dustStack), outputs,
                Lqdfxsextras.id("jei/dust_anvil/" + name(dust) + "/" + name)));
    }

    private static CraftingInput grid(ItemStack tool, DustType dust, int count) {
        List<ItemStack> slots = new ArrayList<>();
        slots.add(tool);
        for (int i = 0; i < 8; i++) slots.add(i < count ? dust.stack(1) : ItemStack.EMPTY);
        return CraftingInput.of(3, 3, slots);
    }

    private static List<ItemStack> items(Predicate<ItemStack> filter) {
        List<ItemStack> stacks = new ArrayList<>();
        BuiltInRegistries.ITEM.forEach(item -> {
            ItemStack stack = new ItemStack(item);
            if (!stack.isEmpty() && filter.test(stack)) stacks.add(stack);
        });
        return stacks;
    }

    private static String name(DustType dust) {
        return dust.name().toLowerCase(Locale.ROOT);
    }
}
