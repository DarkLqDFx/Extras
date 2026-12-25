package work.lqdfxnet.extras.dust;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.StringUtil;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.jspecify.annotations.Nullable;
import work.lqdfxnet.extras.Config;

/**
 * Dust in the right anvil slot: repairs, enchantment infusing and lapis priming. Both loaders call this after the
 * other anvil tweaks. The levels here are final (AnvilReduceCost doesn't halve them), and none of it raises the
 * item's prior work cost.
 *
 * Order: a damaged item is repaired first by its own material's dust. At full durability the dust infuses.
 */
public class DustAnvil {

    public record Result(ItemStack output, int xpLevels, int dustUsed) {
    }

    private record Infusion(Holder<Enchantment> enchantment, int newLevel, int xpLevels, int dust) {
    }

    /** The result, or null if this isn't a dust operation (or there isn't enough dust). */
    public static @Nullable Result apply(ItemStack left, ItemStack right, @Nullable String newName, HolderLookup.Provider registries) {
        DustType dust = DustType.of(right);
        if (dust == null || left.getCount() != 1) return null;

        Result result = repair(left, right, dust);
        if (result == null) result = dust == DustType.LAPIS ? prime(left, right, registries) : infuse(left, right, dust, registries);
        return result == null ? null : rename(left, result, newName);
    }

    // Each dust gives back a quarter of the durability, like an ingot does. Always 1 level
    private static @Nullable Result repair(ItemStack left, ItemStack right, DustType dust) {
        if (!Config.dustRepairs.get() || !left.isDamaged() || !dust.isMaterialOf(left)) return null;

        ItemStack output = left.copy();
        int perDust = Math.max(1, output.getMaxDamage() / 4);
        int used = 0;
        while (output.isDamaged() && used < right.getCount()) {
            output.setDamageValue(output.getDamageValue() - perDust);
            used++;
        }
        return new Result(output, 1, used);
    }

    private static @Nullable Result infuse(ItemStack left, ItemStack right, DustType dust, HolderLookup.Provider registries) {
        if (!Config.dustInfusing.get()) return null;

        Infusion infusion = findInfusion(left, dust, registries);
        if (infusion == null || right.getCount() < infusion.dust()) return null;

        ItemStack output = left.copy();
        EnchantmentHelper.updateEnchantments(output, enchantments -> enchantments.set(infusion.enchantment(), infusion.newLevel()));

        int xpLevels = infusion.xpLevels();
        if (output.remove(DustData.LAPIS_PRIMED.get()) != null) xpLevels = (xpLevels + 1) / 2;
        return new Result(output, xpLevels, infusion.dust());
    }

    private static @Nullable Result prime(ItemStack left, ItemStack right, HolderLookup.Provider registries) {
        if (!Config.dustInfusing.get() || right.getCount() < DustType.LAPIS_PER_PRIME) return null;
        if (left.has(DustData.LAPIS_PRIMED.get()) || !canBeInfused(left, registries)) return null;

        ItemStack output = left.copy();
        output.set(DustData.LAPIS_PRIMED.get(), Unit.INSTANCE);
        return new Result(output, 1, DustType.LAPIS_PER_PRIME);
    }

    private static boolean canBeInfused(ItemStack stack, HolderLookup.Provider registries) {
        for (DustType dust : DustType.values()) {
            if (findInfusion(stack, dust, registries) != null) return true;
        }
        return false;
    }

    private static @Nullable Infusion findInfusion(ItemStack stack, DustType dust, HolderLookup.Provider registries) {
        // Books keep their enchantments somewhere else, and are left to the normal anvil
        if (stack.is(Items.ENCHANTED_BOOK) || stack.is(Items.BOOK)) return null;

        var enchantments = EnchantmentHelper.getEnchantmentsForCrafting(stack);
        for (ResourceKey<Enchantment> key : dust.raises) {
            for (Holder<Enchantment> enchantment : enchantments.keySet()) {
                int level = enchantments.getLevel(enchantment);
                if (enchantment.is(key) && level < enchantment.value().getMaxLevel()) {
                    return new Infusion(enchantment, level + 1, DustType.XP_PER_LEVEL * (level + 1), dust.dustPerLevel * (level + 1));
                }
            }
        }

        if (dust.grant == null) return null;
        Holder<Enchantment> granted = registries.lookupOrThrow(Registries.ENCHANTMENT).get(dust.grant.enchantment()).orElse(null);
        if (granted == null || !granted.value().canEnchant(stack)) return null;
        for (Holder<Enchantment> other : enchantments.keySet()) {
            if (other.is(dust.grant.enchantment()) || !Enchantment.areCompatible(granted, other)) return null;
        }
        return new Infusion(granted, 1, dust.grant.xpLevels(), dust.grant.dust());
    }

    // Renaming at the same time works like it does for any other anvil operation: 1 extra level
    private static Result rename(ItemStack left, Result result, @Nullable String newName) {
        if (newName == null || StringUtil.isBlank(newName)) {
            if (!left.has(DataComponents.CUSTOM_NAME)) return result;
            result.output().remove(DataComponents.CUSTOM_NAME);
        } else {
            if (newName.equals(left.getHoverName().getString())) return result;
            result.output().set(DataComponents.CUSTOM_NAME, Component.literal(newName));
        }
        return new Result(result.output(), result.xpLevels() + 1, result.dustUsed());
    }
}
