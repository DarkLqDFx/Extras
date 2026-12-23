package work.lqdfxnet.extras.fabric.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import work.lqdfxnet.extras.tweaks.misc.PigLitters;

/** Stands in for NeoForge's BabyEntitySpawnEvent. */
@Mixin(Animal.class)
public abstract class AnimalMixin {

    @Inject(method = "spawnChildFromBreeding", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/AgeableMob;setBaby(Z)V"))
    private void lqdfxsextras$pigLitters(ServerLevel level, Animal partner, CallbackInfo ci, @Local AgeableMob offspring) {
        PigLitters.pigLitters(level, (Animal) (Object) this, partner, offspring);
    }
}
