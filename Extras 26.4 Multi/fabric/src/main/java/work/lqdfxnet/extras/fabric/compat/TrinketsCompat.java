package work.lqdfxnet.extras.fabric.compat;

import eu.pb4.trinkets.api.TrinketsApi;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import work.lqdfxnet.extras.platform.WornItem;

import java.util.ArrayList;
import java.util.List;

/**
 * Trinkets Updated is optional. It has no charm slot of its own, so data/trinkets/slots/charm/charm.json adds one,
 * data/trinkets/entities/lqdfxsextras.json gives it to players, and data/trinkets/tags/item/charm/charm.json lists
 * the magnets that fit in it. The back slot for backpacks is one of Trinkets' own (chest/back), so that one only needs
 * the last two: the same entities file and data/trinkets/tags/item/chest/back.json.
 */
public class TrinketsCompat {

    private static final boolean LOADED = FabricLoader.getInstance().isModLoaded("trinkets_updated");

    public static List<WornItem> getWornItems(Player player) {
        return LOADED ? Lookup.getWornItems(player) : List.of();
    }

    public static List<ItemStack> getVisibleItems(LivingEntity entity) {
        return LOADED ? Lookup.getVisibleItems(entity) : List.of();
    }

    // Kept apart so that no Trinkets class is loaded when the mod isn't installed
    private static class Lookup {
        private static List<WornItem> getWornItems(Player player) {
            return TrinketsApi.getAttachment(player).allEquipped(true).stream()
                    .map(slot -> new WornItem(slot.get(), slot::set))
                    .toList();
        }

        // Follows the player's Trinkets choices: hidden slots are skipped and a cosmetic item replaces the real one
        private static List<ItemStack> getVisibleItems(LivingEntity entity) {
            List<ItemStack> visible = new ArrayList<>();
            TrinketsApi.getAttachment(entity).forEachVisible((slot, stack) -> visible.add(stack));
            return visible;
        }
    }
}
