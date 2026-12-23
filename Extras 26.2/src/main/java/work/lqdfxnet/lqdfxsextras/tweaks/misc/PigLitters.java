package work.lqdfxnet.lqdfxsextras.tweaks.misc;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.pig.Pig;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.BabyEntitySpawnEvent;
import work.lqdfxnet.lqdfxsextras.lqdfxsextras;

import static work.lqdfxnet.lqdfxsextras.lqdfxsextras.debugInfo;

@EventBusSubscriber
public class PigLitters {

    /* -----------------------------------------------------------
     * Pig litters - Inspired By Quark Mod
     *  When breeding Pigs, there is a chance for 3 offspring
     * ----------------------------------------------------------- */
    @SubscribeEvent
    public static void pigLitters(BabyEntitySpawnEvent event) {
        if (event.getChild() instanceof Pig) {
            if (event.getChild().level().isClientSide()) return;
            if (!(event.getChild().level() instanceof ServerLevel serverLevel)) return;
            if (!(event.getParentA() instanceof Animal parentA)) return;
            if (!(event.getParentB() instanceof Animal parentB)) return;
            int litterSize = 1 + serverLevel.getRandom().nextInt(2);
            if (lqdfxsextras.debugDev()){
                debugInfo("Pig litters size: " + litterSize);
            }

            if (litterSize > 1) {
                for (int i = 0; i < litterSize; i++) {
                    AgeableMob newChild = parentA.getBreedOffspring(serverLevel, parentB);
                    if (newChild != null) {
                        newChild.setBaby(true);
                        newChild.setPos(parentA.getX(), parentA.getY(), parentA.getZ());
                        newChild.setYRot(parentA.getYRot());
                        serverLevel.addFreshEntityWithPassengers(newChild);
                    }
                }

            }
        }
    }

}

