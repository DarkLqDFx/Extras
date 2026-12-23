package work.lqdfxnet.extras.tweaks.anvil;

import net.minecraft.world.item.ItemStack;

public class AnvilReduceCost {

    /* -----------------------------------------------------------
     * If XP cost is 40+ (Too Expensive!) Adjust it just below (38).
     * Then if it is 2+, adjust by 1/2
     * ----------------------------------------------------------- */
    public static int reduce(int xpCost) {
        if (xpCost >= 40) { xpCost = 38; }
        if (xpCost >= 2) { xpCost = Math.floorDiv(xpCost, 2); }
        return xpCost;
    }

    /* -----------------------------------------------------------
     * Vanilla removes the result at 40+ (Too Expensive!), before the cost is reduced above.
     * True means keep the result. Stacks stay blocked: vanilla uses the same limit to stop
     * a whole stack being enchanted at once for the price of one.
     * ----------------------------------------------------------- */
    public static boolean keepExpensiveResult(ItemStack left) {
        return left.getCount() == 1;
    }
}
