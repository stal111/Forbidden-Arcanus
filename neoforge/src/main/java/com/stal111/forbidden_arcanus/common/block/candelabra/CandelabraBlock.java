package com.stal111.forbidden_arcanus.common.block.candelabra;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CandelabraBlock extends AbstractCandelabraBlock {

    public static final IntegerProperty CANDLES = IntegerProperty.create("candles", 0, 3);
    public static final BooleanProperty X = BooleanProperty.create("x");
    private static final VoxelShape BASE = Shapes.or(Block.box(6, 0, 6, 10, 1, 10), Block.box(6.5, 1, 6.5, 9.5, 4, 9.5));
    private static final VoxelShape[] SHAPES_X = {
            Shapes.or(BASE, Block.box(7, 4, 7, 9, 10, 9), Block.box(6.5, 10, 6.5, 9.5, 12, 9.5)),
            Shapes.or(BASE, Block.box(7, 4, 7, 9, 10, 9), Block.box(6.5, 10, 6.5, 9.5, 12, 9.5), Block.box(7, 12, 7, 9, 16, 9)),
            Shapes.or(BASE, Block.box(7, 4, 7, 9, 7, 9), Block.box(4, 5, 7, 12, 7, 9), Block.box(4, 7, 7, 6, 16, 9), Block.box(10, 7, 7, 12, 16, 9)),
            Shapes.or(BASE, Block.box(7, 4, 7, 9, 16, 9), Block.box(2, 5, 7, 14, 7, 9), Block.box(2, 7, 7, 4, 14, 9), Block.box(12, 7, 7, 14, 14, 9))
    };
    private static final VoxelShape[] SHAPES_Z = {
            SHAPES_X[0],
            SHAPES_X[1],
            Shapes.or(BASE, Block.box(7, 4, 7, 9, 7, 9), Block.box(7, 5, 4, 9, 7, 12), Block.box(7, 7, 4, 9, 16, 6), Block.box(7, 7, 10, 9, 16, 12)),
            Shapes.or(BASE, Block.box(7, 4, 7, 9, 16, 9), Block.box(7, 5, 2, 9, 7, 14), Block.box(7, 7, 2, 9, 14, 4), Block.box(7, 7, 12, 9, 14, 14))
    };

    public CandelabraBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(CANDLES, 0).setValue(LIT, false).setValue(X, true).setValue(WATERLOGGED, false));
    }

    @Override
    public VoxelShape getShapeForState(BlockState state) {
        return (state.getValue(X) ? SHAPES_X : SHAPES_Z)[state.getValue(CANDLES)];
    }

    @Override
    public int maxCandles() {
        return 3;
    }

    @Override
    public int getCurrentCandles(BlockState state) {
        return state.getValue(CANDLES);
    }

    @Override
    public BlockState withCandles(BlockState state, int candles) {
        return state.setValue(CANDLES, candles);
    }

    @Override
    protected boolean canSurvive(@NotNull BlockState state, @NotNull LevelReader level, BlockPos pos) {
        return canSupportCenter(level, pos.below(), Direction.UP);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        boolean water = context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER;
        Direction facing = context.getHorizontalDirection();
        BlockState state = this.defaultBlockState().setValue(X, facing == Direction.NORTH || facing == Direction.SOUTH).setValue(WATERLOGGED, water);
        return state.canSurvive(context.getLevel(), context.getClickedPos()) ? state : null;
    }

    @Override
    public void animateTick(BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull RandomSource random) {
        if (!state.getValue(LIT) || state.getValue(WATERLOGGED)) {
            return;
        }
        int candles = state.getValue(CANDLES);
        boolean x = state.getValue(X);
        double[][] offsets = switch (candles) {
            case 1 -> new double[][]{{0.5, 1.17}};
            case 2 -> new double[][]{{0.31, 1.17}, {0.7, 1.17}};
            case 3 -> new double[][]{{0.5, 1.17}, {0.165, 1.05}, {0.85, 1.05}};
            default -> new double[0][];
        };
        for (double[] o : offsets) {
            double h = x ? o[0] : 0.5;
            double d = x ? 0.5 : o[0];
            level.addParticle(ParticleTypes.SMALL_FLAME, pos.getX() + h, pos.getY() + o[1] - 0.1, pos.getZ() + d, 0, 0, 0);
            if (random.nextFloat() < 0.3F) {
                level.addParticle(ParticleTypes.SMOKE, pos.getX() + h, pos.getY() + o[1], pos.getZ() + d, 0, 0, 0);
            }
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(COLOR, CANDLES, LIT, X, WATERLOGGED);
    }
}
