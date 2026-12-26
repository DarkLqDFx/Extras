package work.lqdfxnet.extras.block.backpack;

import net.blay09.mods.balm.platform.event.callback.BlockCallback;
import net.blay09.mods.balm.platform.event.callback.InteractionEventResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import work.lqdfxnet.extras.item.backpack.BackpackType;

import java.util.Map;

/** What every placed backpack shares: its shape, the side it faces, water, and sneak + right-click to pick it up. */
public abstract class AbstractBackpackBlock extends Block implements SimpleWaterloggedBlock {


    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    // Body with its straps, front pouch, handle. The pouch is on the side the backpack faces
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(3.0D, 0.0D, 5.5D, 13.0D, 13.5D, 11.25D),
            Block.box(4.0D, 0.5D, 4.0D, 12.0D, 7.0D, 5.5D),
            Block.box(6.0D, 13.5D, 8.0D, 10.0D, 14.5D, 9.0D));
    private static final VoxelShape SIDE_POUCHES = Block.box(1.25D, 0.5D, 6.5D, 14.75D, 6.75D, 10.5D);

    private final Map<Direction, VoxelShape> shapes;
    private final BackpackType type;

    protected AbstractBackpackBlock(BackpackType type, Properties properties) {
        super(properties);
        this.type = type;
        this.shapes = Shapes.rotateHorizontal(type == BackpackType.UPGRADED ? Shapes.or(SHAPE, SIDE_POUCHES) : SHAPE);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(WATERLOGGED, false));
    }

    public BackpackType getType() {
        return this.type;
    }

    /** Sneak + right-click pick up. An event, because vanilla skips the block when the off hand holds something. */
    public static void initialize() {
        BlockCallback.Use.EVENT.register(AbstractBackpackBlock::pickUp);
    }

    private static InteractionEventResult pickUp(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND || !player.isSecondaryUseActive() || !player.getMainHandItem().isEmpty()) return InteractionEventResult.DEFAULT;
        if (player.isSpectator() || !player.mayBuild()) return InteractionEventResult.DEFAULT;

        BlockPos pos = hit.getBlockPos();
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof AbstractBackpackBlock backpack)) return InteractionEventResult.DEFAULT;
        if (level.isClientSide()) return InteractionEventResult.SUCCESS;

        ItemStack stack = backpack.toItem(level, pos, player);
        level.removeBlock(pos, false);
        level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(player, state));
        level.playSound(null, pos, SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.BLOCKS, 1.0F, 1.0F);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        return InteractionEventResult.SUCCESS;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, WATERLOGGED);
    }

    // The front faces the player who places it
    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(WATERLOGGED, context.getLevel().getFluidState(context.getClickedPos()).is(Fluids.WATER));
    }

    @Override
    protected @NonNull VoxelShape getShape(BlockState state, @NonNull BlockGetter level, @NonNull BlockPos pos, @NonNull CollisionContext context) {
        return this.shapes.get(state.getValue(FACING));
    }

    @Override
    protected @NonNull BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected @NonNull BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected @NonNull FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource() : super.getFluidState(state);
    }

    @Override
    protected @NonNull BlockState updateShape(BlockState state, @NonNull LevelReader level, @NonNull ScheduledTickAccess ticks, @NonNull BlockPos pos,
                                              @NonNull Direction direction, @NonNull BlockPos neighborPos, @NonNull BlockState neighborState, @NonNull RandomSource random) {
        if (state.getValue(WATERLOGGED)) ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
    }

    /** The item for this placed backpack, with everything that belongs in it. */
    protected ItemStack toItem(Level level, BlockPos pos, Player player) {
        return new ItemStack(this);
    }
}
