package work.lqdfxnet.extras.tweaks;

import work.lqdfxnet.extras.block.backpack.AbstractBackpackBlock;
import work.lqdfxnet.extras.dust.ToolCoating;
import work.lqdfxnet.extras.item.areatool.AreaMining;
import work.lqdfxnet.extras.item.backpack.BackpackOpening;
import work.lqdfxnet.extras.item.buckets.VillagerBucketEvent;
import work.lqdfxnet.extras.item.magnet.MagnetPickup;
import work.lqdfxnet.extras.item.magnet.MagnetToggle;
import work.lqdfxnet.extras.tweaks.armorstand.ArmorStandMannequin;
import work.lqdfxnet.extras.tweaks.misc.Monsters;
import work.lqdfxnet.extras.tweaks.nametags.NameTagRename;
import work.lqdfxnet.extras.tweaks.tools.MiningSpeed;
import work.lqdfxnet.extras.tweaks.tools.ReplantCropBlock;
import work.lqdfxnet.extras.tweaks.tools.Tilling;
import work.lqdfxnet.extras.tweaks.tools.ToolUtilities;
import work.lqdfxnet.extras.tweaks.waxedpoi.WaxedPoi;

/**
 * Hooks up the tweaks that run on Balm's shared events. The rest (anvil, mob griefing, mob spawning, pig litters,
 * bedrock breaking TNT, default item components) have no shared event: see the neoforge and fabric modules.
 */
public class ModTweaks {

    public static void initialize() {
        AreaMining.initialize();
        ArmorStandMannequin.initialize();
        AbstractBackpackBlock.initialize();
        BackpackOpening.initialize();
        MagnetPickup.initialize();
        MagnetToggle.initialize();
        MiningSpeed.initialize();
        Monsters.initialize();
        NameTagRename.initialize();
        ReplantCropBlock.initialize();
        Tilling.initialize();
        ToolCoating.initialize();
        ToolUtilities.initialize();
        VillagerBucketEvent.initialize();
        WaxedPoi.initialize();
    }
}
