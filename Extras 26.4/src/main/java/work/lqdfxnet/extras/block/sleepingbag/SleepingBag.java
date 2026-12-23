package work.lqdfxnet.extras.block.sleepingbag;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.attribute.BedRule;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractBedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * A portable bed. Behaves like the vanilla straw bed (sleep through the night, never sets spawn),
 * but instead of being destroyed it is packed up into the sleeper's inventory when they get up.
 * If the inventory is full the bag is dropped on the ground instead.
 */
public class SleepingBag extends AbstractBedBlock {
    // Same authoring convention as the vanilla straw bed: shapes are built for the NORTH-facing bed
    private static final VoxelShape BASE_SHAPE = Block.column(16.0, 0.0, 3.0);
    // The pillow bump (matches the white wool element in sleepingbag_head.json)
    private static final VoxelShape PILLOW_SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 4.0, 7.0);
    private static final Map<Direction, VoxelShape> FOOT_SHAPES = Util.make(() -> Shapes.rotateHorizontal(BASE_SHAPE));
    private static final Map<Direction, VoxelShape> HEAD_SHAPES = Util.make(() -> Shapes.rotateHorizontal(Shapes.or(BASE_SHAPE, PILLOW_SHAPE)));

    private final DyeColor color;

    public SleepingBag(DyeColor color, BlockBehaviour.Properties properties) {
        super(properties);
        this.color = color;
    }

    public DyeColor getColor() {
        return this.color;
    }

    @Override
    protected @NonNull VoxelShape getShape(BlockState state, @NonNull BlockGetter level, @NonNull BlockPos pos, @NonNull CollisionContext context) {
        Map<Direction, VoxelShape> shapes = state.getValue(PART) == BedPart.HEAD ? HEAD_SHAPES : FOOT_SHAPES;
        return shapes.get(getConnectedDirection(state).getOpposite());
    }

    // Uses the straw bed rule: sleep only when dark, and (by default) not in the Nether / End
    @Override
    protected @NonNull EnvironmentAttribute<BedRule> getBedEnvironmentAttribute() {
        return EnvironmentAttributes.STRAW_BED_RULE;
    }

    // Sleeping bags never set the respawn point, even if a datapack changes the straw bed rule
    @Override
    public @NonNull BedRule getBedRule(@NonNull Level level, @NonNull BlockPos pos) {
        BedRule base = super.getBedRule(level, pos);
        return new BedRule(base.canSleep(), BedRule.Rule.NEVER, base.destroyOnUse(), base.destroyOnLeave(), base.errorMessage());
    }

    // Lay on the 3px base, not on top of the pillow (same trick as the straw bed)
    @Override
    public @NonNull OptionalDouble getSleepHeight(BlockState state, @NonNull Level level, @NonNull BlockPos pos) {
        BlockPos layingOnPos;
        BlockState layingOnState;
        if (state.getValue(PART) == BedPart.HEAD) {
            layingOnPos = pos.relative(getConnectedDirection(state));
            layingOnState = level.getBlockState(layingOnPos);
            if (!layingOnState.is(this) || layingOnState.getValue(PART) != BedPart.FOOT) {
                return OptionalDouble.empty();
            }
        } else {
            layingOnPos = pos;
            layingOnState = state;
        }
        return super.getSleepHeight(layingOnState, level, layingOnPos);
    }

    // Used where the bed rule says the bed can't be used here (Nether / End by default):
    // tell the player and hand the bag back instead of destroying it.
    @Override
    protected @NonNull InteractionResult destroyOnUse(@NonNull BlockState state, @NonNull Level level, @NonNull BlockPos pos, Player player) {
        player.sendOverlayMessage(Component.translatable("block.lqdfxsextras.sleeping_bag.cannot_use_here"));
        packUp(level, pos, state, player);
        return InteractionResult.SUCCESS_SERVER;
    }

    // Always pack the bag up when the sleeper gets out of it, whatever the datapack bed rule says.
    @Override
    public void onStopSleeping(@NonNull Level level, @NonNull BlockPos pos) {
        this.destroyOnLeave(level, pos);
    }

    @Override
    protected void destroyOnLeave(Level level, @NonNull BlockPos pos) {
        if (level.isClientSide()) {
            return;
        }
        BlockState state = level.getBlockState(pos);
        if (!state.is(this)) {
            return;
        }

        // onStopSleeping runs before the player's sleeping position is cleared, so we can still find them
        Player sleeper = null;
        for (Player candidate : level.getEntitiesOfClass(Player.class, new AABB(pos).inflate(2.0))) {
            Optional<BlockPos> sleepingPos = candidate.getSleepingPos();
            if (sleepingPos.isPresent() && sleepingPos.get().equals(pos)) {
                sleeper = candidate;
                break;
            }
        }
        packUp(level, pos, state, sleeper);
    }

    /** Removes both halves and gives the bag to the player, or drops it if there's no room / no player. */
    private void packUp(Level level, BlockPos headPos, BlockState headState, @Nullable Player player) {
        if (level.isClientSide()) {
            return;
        }
        BlockPos footPos = headPos.relative(getConnectedDirection(headState));
        level.removeBlock(headPos, false);
        if (level.getBlockState(footPos).is(this)) {
            level.removeBlock(footPos, false);
        }

        headState.getSounds(level, headPos, null).breakSound().ifPresent(sound ->
                level.playSound(null, headPos, sound.value(), net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 1.0F));

        ItemStack stack = new ItemStack(this);
        if (player != null) {
            player.getInventory().add(stack);
        }
        if (!stack.isEmpty()) {
            Block.popResource(level, headPos, stack);
        }
    }
}
