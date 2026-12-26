package work.lqdfxnet.extras.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.jspecify.annotations.NonNull;

/** Draws a worn backpack on the back of players, armor stands and humanoid mobs, using the backpack's own block model. */
public class BackpackLayer<S extends HumanoidRenderState, M extends HumanoidModel<S>> extends RenderLayer<S, M> {

    /** The worn backpack, filled in by HumanoidMobRendererMixin and stored on the render state by HumanoidRenderStateMixin. */
    public interface Wearer {
        ItemStackRenderState lqdfxsextras$getBackpack();
    }

    // In model pixels, 16 per block. The body is 8 wide and 12 high, its back is 2 behind the middle
    private static final float SCALE = 0.75F;
    private static final float DOWN = 4.5F / 16.0F;
    private static final float BACK = 4.75F / 16.0F;
    private static final float CHESTPLATE = 1.0F / 16.0F; // how much further out it sits on top of a chestplate

    // Baby mobs have a body of 4 wide and 5 high, measured from its middle instead of its top
    private static final float BABY_SCALE = 0.45F;
    private static final float BABY_UP = 2.5F / 16.0F;

    public BackpackLayer(RenderLayerParent<S, M> renderer) {
        super(renderer);
    }

    @Override
    public void submit(@NonNull PoseStack poseStack, @NonNull SubmitNodeCollector collector, int lightCoords, @NonNull S state, float yRot, float xRot) {
        ItemStackRenderState backpack = ((Wearer) state).lqdfxsextras$getBackpack();
        if (backpack.isEmpty()) return;

        poseStack.pushPose();
        this.getParentModel().body.translateAndRotate(poseStack); // follows sneaking and swimming
        // Small armor stands count as babies too, but theirs is the normal model made smaller
        if (state.isBaby && !(state instanceof ArmorStandRenderState)) {
            poseStack.translate(0.0F, -BABY_UP, 0.0F);
            poseStack.scale(BABY_SCALE, BABY_SCALE, BABY_SCALE);
        }
        poseStack.translate(0.0F, DOWN, state.chestEquipment.isEmpty() ? BACK : BACK + CHESTPLATE);
        poseStack.scale(SCALE, -SCALE, -SCALE); // entity models are upside down; this also turns the buckles outwards
        backpack.submit(poseStack, collector, lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
    }
}
