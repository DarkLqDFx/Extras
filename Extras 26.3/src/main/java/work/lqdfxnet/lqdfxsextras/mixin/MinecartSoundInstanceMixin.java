package work.lqdfxnet.lqdfxsextras.mixin;

import net.minecraft.client.resources.sounds.MinecartSoundInstance;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import work.lqdfxnet.lqdfxsextras.tweaks.minecarts.MinecartWoolMuffle;

// The rolling sound every moving minecart makes.
@Mixin(MinecartSoundInstance.class)
public abstract class MinecartSoundInstanceMixin {
    @Shadow @Final private AbstractMinecart minecart;

    @Inject(method = "tick", at = @At("TAIL"))
    private void lqdfxsextras$muffleOnWool(CallbackInfo ci) {
        AbstractSoundInstanceAccessor self = (AbstractSoundInstanceAccessor) (Object) this;
        self.lqdfxsextras$setVolume(self.lqdfxsextras$getVolume() * MinecartWoolMuffle.volumeFactor(this.minecart));
    }
}
