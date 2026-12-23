package work.lqdfxnet.extras.tweaks.misc;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.pig.Pig;
import work.lqdfxnet.extras.Config;
import work.lqdfxnet.extras.Lqdfxsextras;

import static work.lqdfxnet.extras.Lqdfxsextras.debugInfo;

public class PigLitters {

    /* -----------------------------------------------------------
     * Pig litters - Inspired By Quark Mod
     *  When breeding Pigs, there is a chance for 3 offspring
     * ----------------------------------------------------------- */
    public static void pigLitters(ServerLevel serverLevel, Animal parentA, Animal parentB, AgeableMob child) {
        if (child instanceof Pig && pigLittersEnabled()) {
            int litterSize = 1 + serverLevel.getRandom().nextInt(2);
            if (Lqdfxsextras.debugDev()){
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

    private static boolean pigLittersEnabled() { return Config.mrPigLitters.get(); }

}

