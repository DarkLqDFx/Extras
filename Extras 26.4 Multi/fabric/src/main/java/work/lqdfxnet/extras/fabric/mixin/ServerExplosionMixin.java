package work.lqdfxnet.extras.fabric.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import work.lqdfxnet.extras.tweaks.tools.TNTBreaksBedrock;

/** Stands in for NeoForge's ExplosionEvent.Detonate. */
@Mixin(ServerExplosion.class)
public abstract class ServerExplosionMixin {

    @Shadow @Final private ServerLevel level;
    @Shadow @Final private Vec3 center;
    @Shadow @Final private @Nullable Entity source;
    @Shadow @Final private float radius;

    @Inject(method = "hurtEntities", at = @At("HEAD"))
    private void lqdfxsextras$breakBedrock(CallbackInfo ci) {
        if (this.radius >= 1.0E-5F) {
            TNTBreaksBedrock.tntBreaksBedrock(this.level, this.source, this.center);
        }
    }
}
