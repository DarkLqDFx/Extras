package work.lqdfxnet.extras.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import work.lqdfxnet.extras.client.BackpackLayer;

/** Hides the cape while a backpack is worn, like an elytra does. It would stick out through the backpack. */
@Mixin(CapeLayer.class)
public class CapeLayerMixin {

    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/AvatarRenderState;FF)V",
            at = @At("HEAD"), cancellable = true)
    private void lqdfxsextras$hideBehindBackpack(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, AvatarRenderState state,
                                                 float yRot, float xRot, CallbackInfo ci) {
        if (!((BackpackLayer.Wearer) state).lqdfxsextras$getBackpack().isEmpty()) ci.cancel();
    }
}
