package work.lqdfxnet.extras.tweaks;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantable;
import work.lqdfxnet.extras.tweaks.dispenser.ModDispenseBehaviors;

/** Changes to the default components of vanilla items. Each loader calls this from its own event. */
public class DefaultComponentTweaks {

    public static boolean appliesTo(Item item) {
        return isHarness(item) || ModDispenseBehaviors.listFor(item) != null;
    }

    public static void apply(DataComponentMap.Builder builder, HolderLookup.Provider registries, Item item) {
        if (isHarness(item)) {
            builder.set(DataComponents.ENCHANTABLE, new Enchantable(15));
        }
        var dispenseBehavior = ModDispenseBehaviors.listFor(item);
        if (dispenseBehavior != null) {
            builder.set(DataComponents.DISPENSE_BEHAVIOR, registries.getOrThrow(dispenseBehavior));
        }
    }

    private static boolean isHarness(Item item) {
        Identifier id = BuiltInRegistries.ITEM.getKey(item);
        return id.getNamespace().equals("minecraft") && id.getPath().endsWith("_harness");
    }
}
