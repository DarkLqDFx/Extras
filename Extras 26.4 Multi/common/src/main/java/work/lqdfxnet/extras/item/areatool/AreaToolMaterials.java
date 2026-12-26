package work.lqdfxnet.extras.item.areatool;

import net.minecraft.world.item.ToolMaterial;

/**
 * The stats of the Sledge Hammers and Excavators. Compared to the vanilla tools they last longer and mine one step slower.
 * Mining level, enchantability and repair items are the vanilla ones.
 */
public class AreaToolMaterials {

    public static final ToolMaterial IRON = of(ToolMaterial.IRON, 900, 5.0F);
    public static final ToolMaterial DIAMOND = of(ToolMaterial.DIAMOND, 3122, 7.0F);
    public static final ToolMaterial NETHERITE = of(ToolMaterial.NETHERITE, 4062, 8.0F);

    /** Attack damage = 1 (the player) + this + the material's bonus (2, 3, 4), so 5 / 6 / 7. */
    public static final float ATTACK_DAMAGE = 2.0F;
    /** Added to the player's 4.0, so 1.33. */
    public static final float ATTACK_SPEED = -2.67F;

    /**
     * Mining more than one block goes at this share of the normal speed, so 0.5 takes twice as long. It applies after
     * Efficiency and Haste, which would otherwise hide most of it. A single block mines at the normal speed.
     */
    public static final float AREA_SPEED = 0.5F;

    private static ToolMaterial of(ToolMaterial vanilla, int durability, float speed) {
        return new ToolMaterial(vanilla.incorrectBlocksForDrops(), durability, speed, vanilla.attackDamageBonus(),
                vanilla.enchantmentValue(), vanilla.repairItems());
    }
}
