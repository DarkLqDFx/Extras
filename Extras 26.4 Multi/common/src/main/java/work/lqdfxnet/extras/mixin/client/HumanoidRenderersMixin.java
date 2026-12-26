package work.lqdfxnet.extras.mixin.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.ArmorStandRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import work.lqdfxnet.extras.client.BackpackLayer;

/** Lets players, armor stands and humanoid mobs show a worn backpack. */
@Mixin({AvatarRenderer.class, ArmorStandRenderer.class, HumanoidMobRenderer.class})
public abstract class HumanoidRenderersMixin<T extends LivingEntity, S extends HumanoidRenderState, M extends HumanoidModel<S>>
        extends LivingEntityRenderer<T, S, M> {

    private HumanoidRenderersMixin(EntityRendererProvider.Context context, M model, float shadow) {
        super(context, model, shadow);
    }

    @Inject(method = "<init>*", at = @At("TAIL"))
    private void lqdfxsextras$addBackpackLayer(CallbackInfo ci) {
        // Some of these constructors call each other
        if (this.layers.stream().noneMatch(BackpackLayer.class::isInstance)) this.addLayer(new BackpackLayer<>(this));
    }
}
