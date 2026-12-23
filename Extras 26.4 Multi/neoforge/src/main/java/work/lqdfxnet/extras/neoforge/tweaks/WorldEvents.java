package work.lqdfxnet.extras.neoforge.tweaks;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.Animal;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.BabyEntitySpawnEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import work.lqdfxnet.extras.Lqdfxsextras;
import work.lqdfxnet.extras.tweaks.misc.MobSpawning;
import work.lqdfxnet.extras.tweaks.misc.PigLitters;
import work.lqdfxnet.extras.tweaks.tools.TNTBreaksBedrock;

/** NeoForge events that Balm has no shared version of. Fabric uses mixins for these. */
@EventBusSubscriber(modid = Lqdfxsextras.MOD_ID)
public class WorldEvents {

    @SubscribeEvent
    public static void onJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        if (!MobSpawning.allowJoin(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onBabySpawn(BabyEntitySpawnEvent event) {
        if (event.getChild() == null || !(event.getChild().level() instanceof ServerLevel level)) return;
        if (event.getParentA() instanceof Animal parentA && event.getParentB() instanceof Animal parentB) {
            PigLitters.pigLitters(level, parentA, parentB, event.getChild());
        }
    }

    @SubscribeEvent
    public static void onExplosion(ExplosionEvent.Detonate event) {
        if (event.getLevel() instanceof ServerLevel level) {
            TNTBreaksBedrock.tntBreaksBedrock(level, event.getExplosion().getDirectSourceEntity(), event.getExplosion().center());
        }
    }
}
