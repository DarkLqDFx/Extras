package work.lqdfxnet.extras.dust;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ItemLike;
import org.jspecify.annotations.Nullable;
import work.lqdfxnet.extras.item.ModItems;

import java.util.List;
import java.util.function.Supplier;

/**
 * What each dust does. All the balance numbers are here.
 *
 * raises:        enchantments this dust raises by one level in the anvil, first match wins
 * dustPerLevel:  dust needed = this x the new level (Protection III to IV with iron: 4 x 4 = 16)
 * grant:         an enchantment this dust adds from scratch
 * repairs:       gear that can be repaired with this item can also be repaired with the dust
 * coating:       the coating this dust gives a tool in the crafting grid
 */
public enum DustType {
    IRON(() -> ModItems.IRON_DUST, List.of(Enchantments.PROTECTION, Enchantments.UNBREAKING), 4, null, Items.IRON_INGOT, CoatingType.IRON),
    GOLD(() -> ModItems.GOLD_DUST, List.of(Enchantments.FORTUNE, Enchantments.LOOTING), 4, null, Items.GOLD_INGOT, CoatingType.GOLD),
    DIAMOND(() -> ModItems.DIAMOND_DUST, List.of(Enchantments.SHARPNESS, Enchantments.EFFICIENCY), 2, null, Items.DIAMOND, CoatingType.DIAMOND),
    QUARTZ(() -> ModItems.QUARTZ_DUST, List.of(Enchantments.POWER, Enchantments.PUNCH), 4, null, null, CoatingType.QUARTZ),
    // Channeling only has one level, so there is nothing to raise: copper adds it instead
    COPPER(() -> ModItems.COPPER_DUST, List.of(Enchantments.RIPTIDE), 8, new Grant(Enchantments.CHANNELING, 16, 10), Items.COPPER_INGOT, null),
    EMERALD(() -> ModItems.EMERALD_DUST, List.of(), 0, new Grant(Enchantments.MENDING, 16, 20), null, null),
    // Lapis makes the next infusion cheaper, see DustAnvil
    LAPIS(() -> ModItems.LAPIS_LAZULI_DUST, List.of(), 0, null, null, null);

    /** XP levels for raising an enchantment = this x the new level. */
    public static final int XP_PER_LEVEL = 2;
    /** Lapis dust needed to prime an item, which halves the XP cost of its next infusion. */
    public static final int LAPIS_PER_PRIME = 4;

    public record Grant(ResourceKey<Enchantment> enchantment, int dust, int xpLevels) {
    }

    private final Supplier<? extends ItemLike> item;
    public final List<ResourceKey<Enchantment>> raises;
    public final int dustPerLevel;
    public final @Nullable Grant grant;
    private final @Nullable Item repairs;
    public final @Nullable CoatingType coating;

    DustType(Supplier<? extends ItemLike> item, List<ResourceKey<Enchantment>> raises, int dustPerLevel, @Nullable Grant grant, @Nullable Item repairs, @Nullable CoatingType coating) {
        this.item = item;
        this.raises = raises;
        this.dustPerLevel = dustPerLevel;
        this.grant = grant;
        this.repairs = repairs;
        this.coating = coating;
    }

    public static @Nullable DustType of(ItemStack stack) {
        if (stack.isEmpty()) return null;
        for (DustType dust : values()) {
            if (stack.is(dust.item.get().asItem())) return dust;
        }
        return null;
    }

    public ItemStack stack(int count) {
        return new ItemStack(item.get(), count);
    }

    public boolean hasRepairs() {
        return repairs != null;
    }

    /** True if the item is made of this dust's material: whatever the ingot or gem repairs, plus our own iron tools. */
    public boolean isMaterialOf(ItemStack stack) {
        if (repairs == null) return false;
        if (this == IRON && (stack.is(ModItems.TROWEL_ITEM.asItem()) || stack.is(ModItems.CHISEL_ITEM.asItem()))) return true;
        return stack.isValidRepairItem(new ItemStack(repairs));
    }
}
