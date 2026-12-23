package work.lqdfxnet.lqdfxsextras.block.filteredhopper;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Draws the filter item slowly spinning inside the glass box, so it can be read from any angle.
 * Modeled on vanilla BrushableBlockRenderer (the suspicious sand item).
 * Registered in ModClientEvents.
 */
public class FilteredHopperRenderer implements BlockEntityRenderer<FilteredHopperBlockEntity, FilteredHopperRenderer.State> {

    /** Size of the item inside the glass (the glass box is 6 px = 0.375 of a block). */
    private static final float SCALE = 0.25F;
    /** Degrees per tick. 3 = one full turn every 6 seconds. */
    private static final float SPIN_SPEED = 3.0F;

    private final ItemModelResolver itemModelResolver;

    public FilteredHopperRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
    }

    public static class State extends BlockEntityRenderState {
        public final ItemStackRenderState itemState = new ItemStackRenderState();
        public float spin;
    }

    @Override
    public @NonNull State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(@NonNull FilteredHopperBlockEntity blockEntity, @NonNull State state, float partialTicks, @NonNull Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);

        long time = blockEntity.getLevel() != null ? blockEntity.getLevel().getGameTime() : 0L;
        state.spin = ((time % 360L) + partialTicks) * SPIN_SPEED % 360.0F;

        // FIXED is the item frame context: flat items face forward, blocks show as small cubes
        this.itemModelResolver.updateForTopItem(state.itemState, blockEntity.getFilter(), ItemDisplayContext.FIXED,
                blockEntity.getLevel(), null, 0);
    }

    @Override
    public void submit(State state, @NonNull PoseStack poseStack, @NonNull SubmitNodeCollector submitNodeCollector, @NonNull CameraRenderState camera) {
        if (state.itemState.isEmpty()) return;

        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);               // center of the glass box (5..11 px)
        poseStack.rotateDegrees(Axis.YP, state.spin);
        poseStack.scale(SCALE, SCALE, SCALE);
        state.itemState.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();
    }
}
