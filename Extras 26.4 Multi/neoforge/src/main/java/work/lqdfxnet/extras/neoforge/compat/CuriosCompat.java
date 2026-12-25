package work.lqdfxnet.extras.neoforge.compat;

import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.ModList;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import work.lqdfxnet.extras.platform.WornItem;

import java.util.List;

/**
 * Curios is optional. The charm slot itself comes from data: data/lqdfxsextras/curios/entities/player.json gives
 * players the slot, and data/curios/tags/item/charm.json lists the magnets that fit in it.
 */
public class CuriosCompat {

    private static final boolean LOADED = ModList.get().isLoaded("curios");

    public static List<WornItem> getWornItems(Player player) {
        return LOADED ? Lookup.getWornItems(player) : List.of();
    }

    // Kept apart so that no Curios class is loaded when the mod isn't installed
    private static class Lookup {
        private static List<WornItem> getWornItems(Player player) {
            return CuriosApi.getCuriosInventory(player)
                    .map(inventory -> inventory.findCurios(stack -> !stack.isEmpty()).stream()
                            .map(result -> wornItem(inventory, result)).toList())
                    .orElse(List.of());
        }

        private static WornItem wornItem(ICuriosItemHandler inventory, SlotResult result) {
            SlotContext slot = result.slotContext();
            return new WornItem(result.stack(), changed -> inventory.setEquippedCurio(slot.identifier(), slot.index(), changed));
        }
    }
}
