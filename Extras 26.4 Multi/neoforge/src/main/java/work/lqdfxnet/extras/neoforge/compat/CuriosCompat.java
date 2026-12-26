package work.lqdfxnet.extras.neoforge.compat;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import work.lqdfxnet.extras.platform.WornItem;

import java.util.ArrayList;
import java.util.List;

/**
 * Curios is optional. The slots come from data: data/lqdfxsextras/curios/entities/player.json gives players the charm
 * and back slots, and data/curios/tags/item/charm.json and back.json list the magnets and the backpack that fit in them.
 */
public class CuriosCompat {

    private static final boolean LOADED = ModList.get().isLoaded("curios");

    public static List<WornItem> getWornItems(Player player) {
        return LOADED ? Lookup.getWornItems(player) : List.of();
    }

    public static List<ItemStack> getVisibleItems(LivingEntity entity) {
        return LOADED ? Lookup.getVisibleItems(entity) : List.of();
    }

    // Kept apart so that no Curios class is loaded when the mod isn't installed
    private static class Lookup {
        // Reads the slots directly. Curios' own search remembers its answer for the rest of the tick, so it can still
        // return an item that was just taken off
        private static List<WornItem> getWornItems(Player player) {
            List<WornItem> worn = new ArrayList<>();
            CuriosApi.getCuriosInventory(player).ifPresent(inventory -> inventory.getCurios().forEach((name, slots) -> {
                for (int i = 0; i < slots.getSlots(); i++) {
                    int slot = i;
                    ItemStack stack = slots.getStacks().getStackInSlot(slot);
                    if (stack.isEmpty() || !inventory.isSlotActive(name, slot)) continue;
                    worn.add(new WornItem(stack, changed -> inventory.setEquippedCurio(name, slot, changed)));
                }
            }));
            return worn;
        }

        // Follows the player's Curios choices: hidden slots are skipped and a cosmetic item replaces the real one
        private static List<ItemStack> getVisibleItems(LivingEntity entity) {
            List<ItemStack> visible = new ArrayList<>();
            CuriosApi.getCuriosInventory(entity).ifPresent(inventory -> {
                for (ICurioStacksHandler slots : inventory.getCurios().values()) {
                    for (int slot = 0; slot < slots.getSlots(); slot++) {
                        ItemStack cosmetic = slots.getCosmeticStacks().getStackInSlot(slot);
                        if (!cosmetic.isEmpty()) visible.add(cosmetic);
                        else if (slots.getRenders().get(slot)) visible.add(slots.getStacks().getStackInSlot(slot));
                    }
                }
            });
            return visible;
        }
    }
}
