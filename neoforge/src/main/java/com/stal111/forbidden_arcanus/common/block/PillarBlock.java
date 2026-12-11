package com.stal111.forbidden_arcanus.common.block;

import com.stal111.forbidden_arcanus.common.block.properties.ModBlockStateProperties;
import com.stal111.forbidden_arcanus.common.block.properties.PillarType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;
import java.util.function.Function;

/**
 * @author stal111
 * @since 2021-11-26
 */
public class PillarBlock extends RotatedPillarBlock implements SimpleWaterloggedBlock {

    public static final EnumProperty<PillarType> TYPE = ModBlockStateProperties.PILLAR_TYPE;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    private static final Map<Direction.Axis, VoxelShape> SHAFTS = Shapes.rotateAllAxis(Block.boxZ(12.0, 0.0, 16.0));
    private static final Map<Direction, VoxelShape> CAPS = Shapes.rotateAll(Shapes.or(
            Block.boxZ(16.0, 0.0, 2.0),
            Block.boxZ(14.0, 2.0, 3.0)
    ));

    private final Function<BlockState, VoxelShape> shapes;

    public PillarBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.getStateDefinition().any().setValue(TYPE, PillarType.SINGLE).setValue(AXIS, Direction.Axis.Y).setValue(WATERLOGGED, false));
        this.shapes = this.makeShapes();
    }

    private Function<BlockState, VoxelShape> makeShapes() {
        return this.getShapeForEachState(state -> {
            Direction.Axis axis = state.getValue(AXIS);
            VoxelShape shaft = SHAFTS.get(axis);

            return switch (state.getValue(TYPE)) {
                case MIDDLE -> shaft;
                case TOP -> Shapes.or(shaft, CAPS.get(Direction.get(Direction.AxisDirection.POSITIVE, axis)));
                case BOTTOM -> Shapes.or(shaft, CAPS.get(Direction.get(Direction.AxisDirection.NEGATIVE, axis)));
                case SINGLE -> Shapes.or(
                        shaft,
                        CAPS.get(Direction.get(Direction.AxisDirection.POSITIVE, axis)),
                        CAPS.get(Direction.get(Direction.AxisDirection.NEGATIVE, axis))
                );
            };
        }, WATERLOGGED);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.shapes.apply(state);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        LevelReader level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = this.defaultBlockState()
                .setValue(AXIS, context.getClickedFace().getAxis())
                .setValue(WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER);

        return state.setValue(TYPE, calculatePillarType(state, level, pos));
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        Direction rotated = rotation.rotate(Direction.get(Direction.AxisDirection.POSITIVE, state.getValue(AXIS)));

        return state
                .setValue(AXIS, rotated.getAxis())
                .setValue(TYPE, rotated.getAxisDirection() == Direction.AxisDirection.NEGATIVE ? state.getValue(TYPE).getOpposite() : state.getValue(TYPE));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        Direction mirrored = mirror.mirror(Direction.get(Direction.AxisDirection.POSITIVE, state.getValue(AXIS)));

        return mirrored.getAxisDirection() == Direction.AxisDirection.NEGATIVE
                ? state.setValue(TYPE, state.getValue(TYPE).getOpposite())
                : state;
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }

        if (direction.getAxis() != state.getValue(AXIS)) {
            return state;
        }

        return state.setValue(TYPE, calculatePillarType(state, level, pos));
    }

    private static PillarType calculatePillarType(BlockState state, LevelReader level, BlockPos pos) {
        Direction.Axis axis = state.getValue(AXIS);

        BlockState stateDown = level.getBlockState(pos.relative(Direction.get(Direction.AxisDirection.NEGATIVE, axis)));
        BlockState stateUp = level.getBlockState(pos.relative(Direction.get(Direction.AxisDirection.POSITIVE, axis)));

        boolean axisUpEqual = stateUp.is(state.getBlock()) && stateUp.getValue(AXIS) == axis;
        boolean axisDownEqual = stateDown.is(state.getBlock()) && stateDown.getValue(AXIS) == axis;

        return PillarType.getTypeForConnections(axisUpEqual, axisDownEqual);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TYPE, AXIS, WATERLOGGED);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
}
