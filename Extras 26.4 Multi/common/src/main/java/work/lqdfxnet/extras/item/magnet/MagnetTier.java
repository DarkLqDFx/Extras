package work.lqdfxnet.extras.item.magnet;

/**
 * What each magnet can do. The range is how many blocks it reaches out from the player's sides.
 * It reaches half as far above and below, like vanilla pickup (1 block sideways, half a block up and down).
 */
public enum MagnetTier {
    TIER_1(3, false, false),
    TIER_2(6, true, false),
    TIER_3(9, true, true);

    public final int range;
    public final boolean pullsExperience;
    public final boolean hasFilter;

    MagnetTier(int range, boolean pullsExperience, boolean hasFilter) {
        this.range = range;
        this.pullsExperience = pullsExperience;
        this.hasFilter = hasFilter;
    }
}
