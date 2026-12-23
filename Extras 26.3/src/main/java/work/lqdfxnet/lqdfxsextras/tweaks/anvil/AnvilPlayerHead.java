package work.lqdfxnet.lqdfxsextras.tweaks.anvil;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AnvilUpdateEvent;

import java.util.regex.Pattern;

/**
 * <p>Rename a skeleton skull in the anvil to a Minecraft username and get that player's head.
 * Only a plain rename (nothing in the right slot) of a skeleton skull is handled; everything
 * else falls through to vanilla / AnvilReduceCost as before.</p>
 *
 * <p>The head gets an *unresolved* profile (name only). The game looks up the UUID and skin itself
 * and caches it, the same way /give ... player_head{profile:"Name"} does. A name that doesn't
 * exist just shows a default skin.</p>
 **/
@EventBusSubscriber
public class AnvilPlayerHead {

    // Valid Minecraft Java usernames
    private static final Pattern USERNAME = Pattern.compile("[A-Za-z0-9_]{3,16}");

    // LOW so this runs after other anvil handlers; it sets its own output and cost
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void renameSkullToPlayerHead(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft();
        if (!left.is(Items.SKELETON_SKULL) || !event.getRight().isEmpty()) return;

        String name = event.getName() == null ? "" : event.getName().strip();
        if (!USERNAME.matcher(name).matches()) return;

        ItemStack head = new ItemStack(Items.PLAYER_HEAD, left.getCount());
        head.set(DataComponents.PROFILE, ResolvableProfile.createUnresolved(name));

        event.setOutput(head);
        event.setXpCost(1);
        event.setMaterialCost(0);
    }
}
