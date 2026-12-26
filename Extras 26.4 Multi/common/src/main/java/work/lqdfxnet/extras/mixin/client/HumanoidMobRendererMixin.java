package work.lqdfxnet.extras.mixin.client;

import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import work.lqdfxnet.extras.client.BackpackLayer;
import work.lqdfxnet.extras.item.backpack.BackpackItem;

/** Looks up the worn backpack for BackpackLayer. Players and armor stands go through this method too. */
@Mixin(HumanoidMobRenderer.class)
public class HumanoidMobRendererMixin {

    @Inject(method = "extractHumanoidRenderState", at = @At("TAIL"))
    private static void lqdfxsextras$extractBackpack(LivingEntity entity, HumanoidRenderState state, float partialTicks,
                                                     ItemModelResolver itemModelResolver, CallbackInfo ci) {
        ItemStackRenderState backpack = ((BackpackLayer.Wearer) state).lqdfxsextras$getBackpack();
        ItemStack worn = BackpackItem.getShown(entity);
        if (worn.isEmpty()) backpack.clear();
        else itemModelResolver.updateForLiving(backpack, worn, ItemDisplayContext.NONE, entity);
    }
}
