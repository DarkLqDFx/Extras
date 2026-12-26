package work.lqdfxnet.extras.item.areatool;

import net.blay09.mods.balm.platform.event.callback.BlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

/**
 * 3x3 mining: which blocks belong to the area, how fast they mine and breaking them.
 * The outline is in client/AreaOutline, and ServerPlayerGameModeMixin calls breakExtras.
 */
public class AreaMining {

    /** The face the player on this client is looking at, or null if they aren't looking at that block. Set by AreaOutline. */
    public static BiFunction<Player, BlockPos, @Nullable Direction> clientFace = (player, pos) -> null;

    /** Implemented on ServerPlayerGameMode: the face the player last hit, or null if that was another block. */
    public interface FaceTracker {
        @Nullable Direction lqdfxsextras$getMinedFace(BlockPos pos);
    }

    public static void initialize() {
        // Runs on the client and the server, like MiningSpeed. Only multiply: on Fabric this is progress, not speed
        BlockCallback.DigSpeed.EVENT.register(AreaMining::onMiningSpeed);
    }

    /** The blocks that break together with this one. Empty when only the block itself does. */
    public static List<BlockPos> getExtras(Player player, BlockPos center, @Nullable Direction face) {
        ItemStack tool = player.getMainHandItem();
        if (face == null || player.isShiftKeyDown() || !(tool.getItem() instanceof AreaTool)) return List.of();
        if (!canMine(tool, player.level(), center)) return List.of();

        List<BlockPos> extras = new ArrayList<>(8);
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                if (a == 0 && b == 0) continue;
                BlockPos pos = switch (face.getAxis()) {
                    case X -> center.offset(0, a, b);
                    case Y -> center.offset(a, 0, b);
                    case Z -> center.offset(a, b, 0);
                };
                if (canMine(tool, player.level(), pos)) extras.add(pos);
            }
        }
        return extras;
    }

    // Only blocks this tool is meant for and strong enough for. Never bedrock, or anything with a block entity (chests, furnaces...)
    private static boolean canMine(ItemStack tool, BlockGetter level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return !state.hasBlockEntity()
                && state.getDestroySpeed(level, pos) >= 0
                && tool.getDestroySpeed(state) > 1.0F
                && (!state.requiresCorrectToolForDrops() || tool.isCorrectToolForDrops(state));
    }

    // The whole area takes as long as its hardest block, and AREA_SPEED slows it down further
    private static float onMiningSpeed(BlockGetter level, BlockPos pos, BlockState state, Player player, float speed) {
        if (!(player.getMainHandItem().getItem() instanceof AreaTool)) return speed;

        float hardness = state.getDestroySpeed(level, pos);
        if (hardness <= 0) return speed;

        List<BlockPos> extras = getExtras(player, pos, getFace(player, pos));
        if (extras.isEmpty()) return speed;

        float hardest = hardness;
        for (BlockPos extra : extras) {
            hardest = Math.max(hardest, level.getBlockState(extra).getDestroySpeed(level, extra));
        }
        return speed * AreaToolMaterials.AREA_SPEED * hardness / hardest;
    }

    public static @Nullable Direction getFace(Player player, BlockPos pos) {
        return player instanceof ServerPlayer serverPlayer
                ? ((FaceTracker) serverPlayer.gameMode).lqdfxsextras$getMinedFace(pos)
                : clientFace.apply(player, pos);
    }

    /**
     * Breaks the rest of the area the way the player would break each block: drops, enchantments, XP, durability,
     * coatings and other mods' protection all apply per block.
     */
    public static void breakExtras(ServerPlayer player, List<BlockPos> extras) {
        ServerLevel level = player.level();
        for (BlockPos pos : extras) {
            // Check again: the tool can wear out, and breaking one block can change the next
            if (!(player.getMainHandItem().getItem() instanceof AreaTool) || !canMine(player.getMainHandItem(), level, pos)) continue;
            if (!level.mayInteract(player, pos) || level.getServer().isUnderSpawnProtection(level, pos, player)) continue;

            BlockState state = level.getBlockState(pos);
            if (player.gameMode.destroyBlock(pos)) {
                // Other players see the normal break effect. The miner's own client only made it for the block it broke itself
                level.sendParticles(player, new BlockParticleOption(ParticleTypes.BLOCK, state), false, false,
                        pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 20, 0.25, 0.25, 0.25, 0.05);
            }
        }
    }
}
