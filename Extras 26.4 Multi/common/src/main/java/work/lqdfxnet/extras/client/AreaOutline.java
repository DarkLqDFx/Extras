package work.lqdfxnet.extras.client;

import net.blay09.mods.balm.client.platform.event.callback.RenderCallback;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;
import work.lqdfxnet.extras.item.areatool.AreaMining;

import java.util.ArrayList;
import java.util.List;

/** Draws the block outline around every block a Sledge Hammer or Excavator is about to mine. */
public class AreaOutline {

    // Joining nine shapes is too much work to repeat every frame, so keep the last one
    private static List<VoxelShape> lastParts = List.of();
    private static List<BlockPos> lastExtras = List.of();
    private static BlockPos lastPos = BlockPos.ZERO;
    private static VoxelShape lastShape = Shapes.empty();

    public static void initialize() {
        AreaMining.clientFace = AreaOutline::getFace;
        RenderCallback.BlockHighlight.EVENT.register(AreaOutline::extendOutline);
    }

    private static @Nullable Direction getFace(Player player, BlockPos pos) {
        Minecraft minecraft = Minecraft.getInstance();
        return player == minecraft.player
                && minecraft.hitResult instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK
                && hit.getBlockPos().equals(pos) ? hit.getDirection() : null;
    }

    private static BlockOutlineRenderState extendOutline(BlockHitResult hit, Camera camera, BlockOutlineRenderState outline) {
        Player player = Minecraft.getInstance().player;
        if (player == null || outline == null) return outline;

        List<BlockPos> extras = AreaMining.getExtras(player, outline.pos(), hit.getDirection());
        if (extras.isEmpty()) return outline;

        return new BlockOutlineRenderState(outline.pos(), outline.isTranslucent(), outline.highContrast(),
                joinShapes(player, outline.pos(), outline.shape(), extras));
    }

    private static VoxelShape joinShapes(Player player, BlockPos center, VoxelShape centerShape, List<BlockPos> extras) {
        Level level = player.level();
        CollisionContext context = CollisionContext.of(player);
        List<VoxelShape> parts = new ArrayList<>(extras.size() + 1);
        parts.add(centerShape);
        for (BlockPos pos : extras) {
            parts.add(level.getBlockState(pos).getShape(level, pos, context));
        }
        if (center.equals(lastPos) && extras.equals(lastExtras) && parts.equals(lastParts)) return lastShape;

        VoxelShape shape = centerShape;
        for (int i = 0; i < extras.size(); i++) {
            BlockPos offset = extras.get(i).subtract(center);
            shape = Shapes.or(shape, parts.get(i + 1).move(offset.getX(), offset.getY(), offset.getZ()));
        }
        lastPos = center.immutable();
        lastExtras = extras;
        lastParts = parts;
        lastShape = shape;
        return shape;
    }
}
