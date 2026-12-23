package work.lqdfxnet.lqdfxsextras.tweaks.anvil;

import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AnvilUpdateEvent;

@EventBusSubscriber
public class AnvilReduceCost {

    @SubscribeEvent
    public static void reduceCost(AnvilUpdateEvent event) {

        int xpCost = event.getXpCost();
        /* -----------------------------------------------------------
         * If XP cost is 40+ (Too Expensive!) Adjust it just below (38).
         * Then if it is 2+, adjust by 1/2
         * ----------------------------------------------------------- */
        if (event.getXpCost() >= 40) { xpCost = 38; }
        if (xpCost >=2) { xpCost = Math.floorDiv(xpCost,2); }

        event.setXpCost(xpCost);
    }
}
