package work.lqdfxnet.extras.item.backpack;

import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import work.lqdfxnet.extras.tag.ModTags;

/** The kinds of backpack, with how many slots they have (9 per row) and what goes in each slot. */
public enum BackpackType {

    /** 3 rows for anything. */
    BASIC(27),
    /** The same 3 rows, plus a row of 4 slots for shulker boxes and 5 for tools and weapons. */
    UPGRADED(36),
    /** Shows the player's ender chest, which takes anything. */
    ENDER(27);

    private static final int GENERAL_SLOTS = 27;
    private static final int SHULKER_SLOTS = 4;

    private final int slots;

    BackpackType(int slots) {
        this.slots = slots;
    }

    public int slots() {
        return this.slots;
    }

    /** The slots after the general ones. Shift-click tries these first. */
    public boolean hasSpecialSlots() {
        return this.slots > GENERAL_SLOTS;
    }

    public static int firstSpecialSlot() {
        return GENERAL_SLOTS;
    }

    public static boolean isShulkerSlot(int slot) {
        return slot >= GENERAL_SLOTS && slot < GENERAL_SLOTS + SHULKER_SLOTS;
    }

    public static boolean isToolSlot(int slot) {
        return slot >= GENERAL_SLOTS + SHULKER_SLOTS;
    }

    /** General slots refuse shulker boxes and backpacks, so storage can't be nested without end. */
    public boolean canHold(int slot, ItemStack stack) {
        if (this == ENDER) return true;
        if (isShulkerSlot(slot)) return stack.is(ItemTags.SHULKER_BOXES);
        if (isToolSlot(slot)) return isTool(stack);
        return stack.getItem().canFitInsideContainerItems();
    }

    // The tag covers vanilla and most mods. The components catch modded tools that aren't in it
    private static boolean isTool(ItemStack stack) {
        return stack.getItem().canFitInsideContainerItems()
                && (stack.is(ModTags.Items.BACKPACK_TOOLS) || stack.has(DataComponents.TOOL) || stack.has(DataComponents.WEAPON));
    }
}
