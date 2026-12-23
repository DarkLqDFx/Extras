package work.lqdfxnet.lqdfxsextras.block.filteredhopper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.lqdfxsextras.block.ModBlockEntities;

import java.util.Map;

/**
 * <p>A one-slot item filter that sits under a hopper and feeds a duct (or any inventory).</p>
 *
 * <ul>
 *   <li>Input is always the top. It PULLS one matching item every 8 ticks from the block above,
 *       but only if that block is in the {@code lqdfxsextras:filter_pull_sources} tag (hoppers by default).
 *       Hoppers/ducts pointed at it can also push in, but only matching items are accepted.</li>
 *   <li>Output is set at placement like a hopper (N/S/E/W/down) and pushes into any inventory, like the duct.</li>
 *   <li>No filter set = it pulls nothing and accepts nothing.</li>
 * </ul>
 *
 * <p>Right-click opens a screen with the filter (ghost) slot and the one item slot.
 * Sneak while placing to put a block against it.</p>
 *
 * <p>Waterloggable like chains and lanterns. Right-click opens the screen, so sneak + right-click
 * with a water bucket to waterlog it (or an empty bucket to drain it), same as a chest.</p>
 *
 * <p>Models: blockstates/filtered_hopper.json - filtered_hopper.json (glass + top input collar, never rotates)
 * plus filtered_hopper_output.json (output collar, authored facing north, turned by FACING).
 * The filter item is drawn spinning inside the glass by {@link FilteredHopperRenderer}.</p>
 */
public class FilteredHopperBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {

    // Same property the vanilla hopper uses: every direction except UP.
    public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING_HOPPER;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    //  Shapes - must match the models (all values in pixels)

    // filtered_hopper.json: glass box (6..10) + top input stub (y 10..15)
    // + top collar (6x6 at y 15..15.5, 8x8 at y 15.5..16)
    private static final VoxelShape BODY = Shapes.or(
            Block.box(6, 6, 6, 10, 10, 10),       // glass box
            Block.box(6, 10, 6, 10, 15, 10),      // top stub
            Block.box(5, 15, 5, 11, 15.5, 11),    // inner collar ring
            Block.box(4, 15.5, 4, 12, 16, 12));   // outer collar ring

    // filtered_hopper_output.json, authored facing north: stub (z 1..6) + collar
    // (6x6 at z 0.5..1, 8x8 at z 0..0.5). Shapes.rotateAll turns it to the other sides.
    private static final Map<Direction, VoxelShape> OUTPUT = Shapes.rotateAll(Shapes.or(
            Block.box(6, 6, 1, 10, 10, 6),        // stub
            Block.box(5, 5, 0.5, 11, 11, 1),      // inner collar ring
            Block.box(4, 4, 0, 12, 12, 0.5)));    // outer collar ring

    private static final Map<Direction, VoxelShape> SHAPES = Map.of(
            Direction.NORTH, Shapes.or(BODY, OUTPUT.get(Direction.NORTH)),
            Direction.SOUTH, Shapes.or(BODY, OUTPUT.get(Direction.SOUTH)),
            Direction.EAST,  Shapes.or(BODY, OUTPUT.get(Direction.EAST)),
            Direction.WEST,  Shapes.or(BODY, OUTPUT.get(Direction.WEST)),
            Direction.DOWN,  Shapes.or(BODY, OUTPUT.get(Direction.DOWN)));

    public FilteredHopperBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.DOWN).setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, WATERLOGGED);
    }

    @Override
    protected @NonNull VoxelShape getShape(@NonNull BlockState state, @NonNull BlockGetter level, @NonNull BlockPos pos, @NonNull CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    // Placement: exactly like a hopper. Points INTO the block you click; clicking a floor or ceiling points it down.
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction direction = context.getClickedFace().getOpposite();
        return defaultBlockState()
                .setValue(FACING, direction.getAxis() == Direction.Axis.Y ? Direction.DOWN : direction)
                .setValue(WATERLOGGED, context.getLevel().getFluidState(context.getClickedPos()).is(Fluids.WATER));
    }

    // Waterlogging (same as chains, lanterns, etc.)
    @Override
    protected @NonNull BlockState updateShape(@NonNull BlockState state, @NonNull LevelReader level, @NonNull ScheduledTickAccess ticks, @NonNull BlockPos pos,
                                              @NonNull Direction directionToNeighbour, @NonNull BlockPos neighbourPos, @NonNull BlockState neighbourState,
                                              @NonNull RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));   // keep the water flowing out of it
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    @Override
    protected @NonNull FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected @NonNull BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected @NonNull BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }

    @Override
    protected @NonNull InteractionResult useWithoutItem(@NonNull BlockState state, @NonNull Level level, @NonNull BlockPos pos,
                                                        @NonNull Player player, @NonNull BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof FilteredHopperBlockEntity filter) {
            player.openMenu(filter);
        }
        return InteractionResult.SUCCESS;
    }

    // Block entity + ticking (server only)
    @Override
    public BlockEntity newBlockEntity(@NonNull BlockPos pos, @NonNull BlockState state) {
        return new FilteredHopperBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, @NonNull BlockState state, @NonNull BlockEntityType<T> type) {
        return level.isClientSide()
                ? null
                : createTickerHelper(type, ModBlockEntities.FILTERED_HOPPER_BE.get(), FilteredHopperBlockEntity::serverTick);
    }
}
