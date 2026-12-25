package work.lqdfxnet.extras.fabric.compat;

import eu.pb4.trinkets.api.TrinketsApi;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.entity.player.Player;
import work.lqdfxnet.extras.platform.WornItem;

import java.util.List;

/**
 * Trinkets Updated is optional. It has no charm slot of its own, so data/trinkets/slots/charm/charm.json adds one,
 * data/trinkets/entities/lqdfxsextras.json gives it to players, and data/trinkets/tags/item/charm/charm.json lists
 * the magnets that fit in it.
 */
public class TrinketsCompat {

    private static final boolean LOADED = FabricLoader.getInstance().isModLoaded("trinkets_updated");

    public static List<WornItem> getWornItems(Player player) {
        return LOADED ? Lookup.getWornItems(player) : List.of();
    }

    // Kept apart so that no Trinkets class is loaded when the mod isn't installed
    private static class Lookup {
        private static List<WornItem> getWornItems(Player player) {
            return TrinketsApi.getAttachment(player).allEquipped(true).stream()
                    .map(slot -> new WornItem(slot.get(), slot::set))
                    .toList();
        }
    }
}
