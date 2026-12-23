package work.lqdfxnet.lqdfxsextras.block.duct;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.WorldlyContainerHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.lqdfxsextras.block.ModBlockEntities;

import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * <p>A hopper-style item duct that can point in any of the six directions.</p>
 *
 * <p>It only PUSHES: it never pulls from the container behind it. Hoppers, droppers,
 * dispensers and other ducts insert into it, and it passes those items on to
 * the container it is facing, one item per 8 ticks.</p>
 *
 * <p>Visuals (see blockstates/duct_block.json, which is a multipart model): every side has a
 * three-way state - NONE (nothing there), PLAIN (connects to another duct, no collar, a
 * seamless pipe) or COLLAR (connects to a hopper/dropper/dispenser feeding in, or an
 * inventory being fed - shows the decorative collar ring).</p>
 */
public class DuctBlock extends BaseEntityBlock {

    public static final MapCodec<DuctBlock> CODEC = simpleCodec(DuctBlock::new);

    // What, if anything, is connected on a given side of the duct.
    public enum ConnectionType implements StringRepresentable {
        NONE, PLAIN, COLLAR;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /**
     * One property per absolute side. Whichever side equals FACING is the output side
     * (PLAIN/COLLAR/NONE based on what it pushes into); every other side is a potential
     * input (PLAIN/COLLAR/NONE based on what pushes into it).
     */
    private static final Map<Direction, EnumProperty<ConnectionType>> CONN = Map.of(
            Direction.NORTH, EnumProperty.create("north", ConnectionType.class),
            Direction.EAST, EnumProperty.create("east", ConnectionType.class),
            Direction.SOUTH, EnumProperty.create("south", ConnectionType.class),
            Direction.WEST, EnumProperty.create("west", ConnectionType.class),
            Direction.UP, EnumProperty.create("up", ConnectionType.class),
            Direction.DOWN, EnumProperty.create("down", ConnectionType.class));

    /**
     <p>Shapes (selection box + collision)</p>
     <p>Must match the models: duct_block.json, duct_arm.json, duct_arm_plain.json,
     duct_connector.json, duct_output_plain.json.
     Every model is authored facing north; the other sides are the same boxes turned.</p>

     <p>The body is just a small cube with no nozzle of its own. So PLAIN and COLLAR are
     the same shape whichever side they're on - the output side and an input side both
     need to reach all the way from the body out to the block edge.</p>
     **/

    // Rotation-invariant: the same box on every facing. Matches the rebuilt duct_block.json.
    private static final VoxelShape BODY_CUBE = Block.box(6, 6, 6, 10, 10, 10);

    // Plain connection (to another duct): a straight 4x4 tube, no collar, all the way from
    // the body to the block edge. Matches duct_arm_plain.json and duct_output_plain.json.
    private static final Map<Direction, VoxelShape> PLAIN = Map.of(
            Direction.NORTH, Block.box(6, 6, 0, 10, 10, 6),
            Direction.SOUTH, Block.box(6, 6, 10, 10, 10, 16),
            Direction.EAST,  Block.box(10, 6, 6, 16, 10, 10),
            Direction.WEST,  Block.box(0, 6, 6, 6, 10, 10),
            Direction.UP,    Block.box(6, 10, 6, 10, 16, 10),
            Direction.DOWN,  Block.box(6, 0, 6, 10, 6, 10));

    // Collared connection (to a hopper/dropper/dispenser, or to an inventory being fed): a
    // 4x4 stub from the body plus a 8x8 flared collar at the block edge.
    // Matches duct_arm.json and duct_connector.json.
    private static final Map<Direction, VoxelShape> COLLAR = Map.of(
            Direction.NORTH, Shapes.or(Block.box(6, 6, 2, 10, 10, 6), Block.box(4, 4, 0, 12, 12, 2)),
            Direction.SOUTH, Shapes.or(Block.box(6, 6, 10, 10, 10, 14), Block.box(4, 4, 14, 12, 12, 16)),
            Direction.EAST,  Shapes.or(Block.box(10, 6, 6, 14, 10, 10), Block.box(14, 4, 4, 16, 12, 12)),
            Direction.WEST,  Shapes.or(Block.box(2, 6, 6, 6, 10, 10), Block.box(0, 4, 4, 2, 12, 12)),
            Direction.UP,    Shapes.or(Block.box(6, 10, 6, 10, 14, 10), Block.box(4, 14, 4, 12, 16, 12)),
            Direction.DOWN,  Shapes.or(Block.box(6, 2, 6, 10, 6, 10), Block.box(4, 0, 4, 12, 2, 12)));

    /** Every possible state's shape, worked out once (same trick vanilla fences and walls use). */
    private final Map<BlockState, VoxelShape> shapes;

    public DuctBlock(Properties properties) {
        super(properties);

        BlockState defaults = stateDefinition.any().setValue(BlockStateProperties.FACING, Direction.DOWN);
        for (EnumProperty<ConnectionType> prop : CONN.values()) {
            defaults = defaults.setValue(prop, ConnectionType.NONE);
        }
        registerDefaultState(defaults);

        this.shapes = stateDefinition.getPossibleStates().stream()
                .collect(Collectors.toMap(Function.identity(), DuctBlock::buildShape));
    }

    private static VoxelShape buildShape(BlockState state) {
        VoxelShape shape = BODY_CUBE;

        for (Direction side : Direction.values()) {
            ConnectionType type = state.getValue(CONN.get(side));
            if (type == ConnectionType.NONE) continue;

            VoxelShape piece = type == ConnectionType.COLLAR ? COLLAR.get(side) : PLAIN.get(side);
            shape = Shapes.or(shape, piece);
        }
        return shape;
    }

    @Override
    protected MapCodec<DuctBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.shapes.get(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BlockStateProperties.FACING,
                CONN.get(Direction.NORTH), CONN.get(Direction.EAST), CONN.get(Direction.SOUTH),
                CONN.get(Direction.WEST), CONN.get(Direction.UP), CONN.get(Direction.DOWN));
    }

    /* -----------------------------------------------------------
     * Placement: like a hopper, the duct points INTO the block you click,
     * so it feeds whatever you placed it against.
     * (Click a ceiling to point up, a floor to point down, a wall to point sideways.)
     * ----------------------------------------------------------- */

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState()
                .setValue(BlockStateProperties.FACING, context.getClickedFace().getOpposite());
        return withConnections(state, context.getLevel(), context.getClickedPos());
    }

    /** Runs whenever a neighboring block changes, so arms and the connector appear and disappear. */
    @Override
    protected @NonNull BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
                                              Direction directionToNeighbour, BlockPos neighbourPos, BlockState neighbourState,
                                              RandomSource random) {
        return withConnections(state, level, pos);
    }

    @Override
    protected @NonNull BlockState rotate(BlockState state, Rotation rotation) {
        BlockState rotated = state.setValue(BlockStateProperties.FACING, rotation.rotate(state.getValue(BlockStateProperties.FACING)));
        for (Direction side : Direction.values()) {
            rotated = rotated.setValue(CONN.get(rotation.rotate(side)), state.getValue(CONN.get(side)));
        }
        return rotated;
    }

    @Override
    protected @NonNull BlockState mirror(BlockState state, Mirror mirror) {
        BlockState mirrored = state.setValue(BlockStateProperties.FACING, mirror.mirror(state.getValue(BlockStateProperties.FACING)));
        for (Direction side : Direction.values()) {
            mirrored = mirrored.setValue(CONN.get(mirror.mirror(side)), state.getValue(CONN.get(side)));
        }
        return mirrored;
    }

    /* -----------------------------------------------------------
     * Connection rules
     * ----------------------------------------------------------- */

    private static BlockState withConnections(BlockState state, LevelReader level, BlockPos pos) {
        Direction facing = state.getValue(BlockStateProperties.FACING);

        for (Direction side : Direction.values()) {
            BlockPos neighbourPos = pos.relative(side);
            BlockState neighbourState = level.getBlockState(neighbourPos);
            ConnectionType type;

            if (side == facing) {
                // Output side: connect to anything that can be pushed into.
                // Another duct always accepts (it has an inventory) - PLAIN, no collar.
                // Anything else that accepts - COLLAR. Nothing there - NONE.
                if (isDuct(neighbourState)) {
                    type = ConnectionType.PLAIN;
                } else if (acceptsItems(level, neighbourPos, side.getOpposite())) {
                    type = ConnectionType.COLLAR;
                } else {
                    type = ConnectionType.NONE;
                }
            } else {
                // Any other side: only connect to things that push into us.
                // Another duct facing us - PLAIN, no collar. A hopper/dropper/dispenser - COLLAR.
                if (!pushesInto(neighbourState, side.getOpposite())) {
                    type = ConnectionType.NONE;
                } else {
                    type = isDuct(neighbourState) ? ConnectionType.PLAIN : ConnectionType.COLLAR;
                }
            }

            state = state.setValue(CONN.get(side), type);
        }
        return state;
    }

    private static boolean isDuct(BlockState state) {
        return state.getBlock() instanceof DuctBlock;
    }

    /**
     * Does this neighbor push items toward us?
     *
     * @param towardUs the direction from the neighbor to this duct
     *                 (a hopper facing that way is pointing at us)
     *
     * Add other mods' hopper-like blocks here if you want them to connect.
     */
    private static boolean pushesInto(BlockState neighbour, Direction towardUs) {
        if (neighbour.is(Blocks.HOPPER)) {
            return neighbour.getValue(HopperBlock.FACING) == towardUs;
        }
        if (neighbour.getBlock() instanceof DispenserBlock) {   // dispenser and dropper
            return neighbour.getValue(DispenserBlock.FACING) == towardUs;
        }
        if (neighbour.getBlock() instanceof DuctBlock) {
            return neighbour.getValue(BlockStateProperties.FACING) == towardUs;
        }
        return false;
    }

    /**
     * Is there an inventory at this position that items can be pushed into?
     *
     * @param insertFace the side of the neighbor we would be pushing into (pointing back at us)
     */
    private static boolean acceptsItems(LevelReader level, BlockPos neighbourPos, Direction insertFace) {
        if (level.getBlockState(neighbourPos).getBlock() instanceof WorldlyContainerHolder) {   // composter and friends
            return true;
        }

        BlockEntity blockEntity = level.getBlockEntity(neighbourPos);
        if (blockEntity instanceof WorldlyContainer worldly) {   // furnaces, brewing stands...
            return worldly.getSlotsForFace(insertFace).length > 0;
        }
        if (blockEntity instanceof Container) {                  // chests, barrels, hoppers, ducts...
            return true;
        }

        // Storage mods that don't implement the vanilla Container interface (e.g. their own
        // custom block entity) usually still expose the standard IItemHandler capability for
        // interop with pipes, hoppers, and other automation - fall back to checking for that.
        // getCapability() needs a real Level, not just a LevelReader (world-gen passes those).
        if (level instanceof Level realLevel) {
            return realLevel.getCapability(Capabilities.Item.BLOCK, neighbourPos, insertFace) != null;
        }
        return false;
    }

    /* -----------------------------------------------------------
     * Block entity + ticking (server only)
     * ----------------------------------------------------------- */

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DuctBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide()
                ? null
                : createTickerHelper(type, ModBlockEntities.DUCTBLOCK_BE.get(), DuctBlockEntity::serverTick);
    }

    /* -----------------------------------------------------------
     * Right-click opens the 5 slot hopper screen so you can see what is inside
     * ----------------------------------------------------------- */

    @Override
    protected @NonNull InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof DuctBlockEntity duct) {
            player.openMenu(duct);
        }
        return InteractionResult.SUCCESS;
    }
}