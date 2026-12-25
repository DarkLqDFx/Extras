package work.lqdfxnet.extras.item.magnet;

import net.blay09.mods.balm.platform.event.callback.ServerTickCallback;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;
import work.lqdfxnet.extras.platform.PlatformHooks;
import work.lqdfxnet.extras.platform.WornItem;

import java.util.List;

/**
 * Every tick, picks up what's inside the magnet's range. Vanilla does the same with a smaller box in Player.aiStep,
 * and still does: this only adds to it, so a filter never stops items you walk over.
 * Only items and XP are touched. Making the vanilla box itself bigger would also reach arrows and slimes.
 */
public class MagnetPickup {

    public static void initialize() {
        ServerTickCallback.ServerPlayerTick.AFTER.register(MagnetPickup::onPlayerTick);
    }

    private static void onPlayerTick(ServerPlayer player) {
        if (player.isSpectator() || !player.isAlive()) return;

        ItemStack magnet = findStrongestEnabled(player);
        if (magnet == null) return;

        MagnetTier tier = ((MagnetItem) magnet.getItem()).tier;
        Entity vehicle = player.getVehicle();
        AABB body = vehicle != null && !vehicle.isRemoved()
                ? player.getBoundingBox().minmax(vehicle.getBoundingBox())
                : player.getBoundingBox();
        AABB area = body.inflate(tier.range, 0.5 * tier.range, tier.range);

        MagnetFilter filter = tier.hasFilter ? MagnetItem.getFilter(magnet) : MagnetFilter.DEFAULT;
        // playerTouch keeps the vanilla rules: pickup delay, items meant for another player, full inventory
        for (ItemEntity item : player.level().getEntitiesOfClass(ItemEntity.class, area,
                item -> !item.hasPickUpDelay() && filter.allows(item.getItem()))) {
            item.playerTouch(player);
        }

        // One orb at a time, like vanilla
        if (tier.pullsExperience && player.takeXpDelay == 0) {
            List<ExperienceOrb> orbs = player.level().getEntitiesOfClass(ExperienceOrb.class, area);
            if (!orbs.isEmpty()) {
                Util.getRandom(orbs, player.getRandom()).playerTouch(player);
            }
        }
    }

    /** Magnets don't add up: the highest tier that's switched on is the only one that works. */
    private static @Nullable ItemStack findStrongestEnabled(ServerPlayer player) {
        ItemStack best = null;
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            best = stronger(best, inventory.getItem(slot));
        }
        for (WornItem worn : PlatformHooks.INSTANCE.getWornAccessories(player)) {
            best = stronger(best, worn.stack());
        }
        return best;
    }

    private static @Nullable ItemStack stronger(@Nullable ItemStack best, ItemStack stack) {
        if (!(stack.getItem() instanceof MagnetItem magnet) || !MagnetItem.isEnabled(stack)) return best;
        return best == null || magnet.tier.compareTo(((MagnetItem) best.getItem()).tier) > 0 ? stack : best;
    }
}
