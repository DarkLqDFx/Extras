package work.lqdfxnet.extras.neoforge.tweaks;

import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityMobGriefingEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import work.lqdfxnet.extras.Lqdfxsextras;
import work.lqdfxnet.extras.tweaks.misc.MobGriefing;

@EventBusSubscriber(modid = Lqdfxsextras.MOD_ID)
public class MobGriefingEvents {

    /* -----------------------------------------------------------
     * onFarmlandTrample - (because this has its own event call)
     * Stop non-player entities from trampling farmland.
     * ----------------------------------------------------------- */
    @SubscribeEvent
    public static void onFarmlandTrample(BlockEvent.FarmlandTrampleEvent event) {
        if (event.getEntity().level().isClientSide()) return;
        if (!MobGriefing.canTrample(event.getEntity())) event.setCanceled(true);
    }

    /* -----------------------------------------------------------
     * onMobGriefing
     * Per entity griefing settings
     * ----------------------------------------------------------- */
    @SubscribeEvent
    public static void onMobGriefing(final EntityMobGriefingEvent event) {
        Entity entity = event.getEntity();
        if (entity.level().isClientSide()) return;

        // Only ever switch griefing off: when the config allows it, the mob_griefing game rule still decides
        if (MobGriefing.isDisabledFor(entity)) event.setCanGrief(false);
    }
}
