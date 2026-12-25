package work.lqdfxnet.extras.platform;

import net.minecraft.world.item.ItemStack;

import java.util.function.Consumer;

/**
 * An item in an accessory slot that another mod adds.
 *
 * @param stack what's in the slot. Copy it before changing it, and put the changed copy back with setter
 */
public record WornItem(ItemStack stack, Consumer<ItemStack> setter) {}
