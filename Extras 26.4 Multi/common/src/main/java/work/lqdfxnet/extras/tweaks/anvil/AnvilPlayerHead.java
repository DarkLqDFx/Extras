package work.lqdfxnet.extras.tweaks.anvil;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;
import org.jspecify.annotations.Nullable;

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
public class AnvilPlayerHead {

    // Valid Minecraft Java usernames
    private static final Pattern USERNAME = Pattern.compile("[A-Za-z0-9_]{3,16}");

    /** The player head this rename gives, or null if it is any other anvil operation. Costs 1 level. */
    public static @Nullable ItemStack rename(ItemStack left, ItemStack right, @Nullable String newName) {
        if (!left.is(Items.SKELETON_SKULL) || !right.isEmpty()) return null;

        String name = newName == null ? "" : newName.strip();
        if (!USERNAME.matcher(name).matches()) return null;

        ItemStack head = new ItemStack(Items.PLAYER_HEAD, left.getCount());
        head.set(DataComponents.PROFILE, ResolvableProfile.createUnresolved(name));
        return head;
    }
}
