package work.lqdfxnet.extras.mixin;

import net.minecraft.client.resources.sounds.RidingEntitySoundInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import work.lqdfxnet.extras.tweaks.minecarts.MinecartWoolMuffle;

// The extra sound the player hears while sitting inside a minecart. RidingMinecartSoundInstance
// has no tick() of its own, so hook the parent class and filter to minecarts.
@Mixin(RidingEntitySoundInstance.class)
public abstract class RidingEntitySoundInstanceMixin {
    @Shadow @Final private Entity entity;

    @Inject(method = "tick", at = @At("TAIL"))
    private void lqdfxsextras$muffleOnWool(CallbackInfo ci) {
        if (this.entity instanceof AbstractMinecart minecart) {
            AbstractSoundInstanceAccessor self = (AbstractSoundInstanceAccessor) (Object) this;
            self.lqdfxsextras$setVolume(self.lqdfxsextras$getVolume() * MinecartWoolMuffle.volumeFactor(minecart));
        }
    }
}
