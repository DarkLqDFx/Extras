package work.lqdfxnet.extras.neoforge.tweaks;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import work.lqdfxnet.extras.Lqdfxsextras;
import work.lqdfxnet.extras.tweaks.anvil.AnvilPlayerHead;
import work.lqdfxnet.extras.tweaks.anvil.AnvilReduceCost;

@EventBusSubscriber(modid = Lqdfxsextras.MOD_ID)
public class AnvilEvents {

    @SubscribeEvent
    public static void reduceCost(AnvilUpdateEvent event) {
        event.setXpCost(AnvilReduceCost.reduce((int) event.getXpCost()));
    }

    // LOW so this runs after other anvil handlers; it sets its own output and cost
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void renameSkullToPlayerHead(AnvilUpdateEvent event) {
        ItemStack head = AnvilPlayerHead.rename(event.getLeft(), event.getRight(), event.getName());
        if (head == null) return;

        event.setOutput(head);
        event.setXpCost(1);
        event.setMaterialCost(0);
    }
}
