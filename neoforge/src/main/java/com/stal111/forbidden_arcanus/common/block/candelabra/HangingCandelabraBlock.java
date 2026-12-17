package com.stal111.forbidden_arcanus.common.block.candelabra;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class HangingCandelabraBlock extends AbstractCandelabraBlock {

    public static final BooleanProperty CANDLE = BooleanProperty.create("candle");
    private static final VoxelShape SHAPE = Shapes.or(Block.box(6, 12, 6, 10, 13, 10), Block.box(5, 3, 5, 11, 12, 11));

    public HangingCandelabraBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(CANDLE, false).setValue(LIT, false).setValue(WATERLOGGED, false));
    }

    @Override
    public @NotNull String getDescriptionId() {
        return this.asItem().getDescriptionId();
    }

    @Override
    public VoxelShape getShapeForState(BlockState state) {
        return SHAPE;
    }

    @Override
    public int maxCandles() {
        return 1;
    }

    @Override
    public int getCurrentCandles(BlockState state) {
        return state.getValue(CANDLE) ? 1 : 0;
    }

    @Override
    public BlockState withCandles(BlockState state, int candles) {
        return state.setValue(CANDLE, candles > 0);
    }

    @Override
    protected boolean canSurvive(@NotNull BlockState state, @NotNull LevelReader level, BlockPos pos) {
        return canSupportCenter(level, pos.above(), Direction.DOWN);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        boolean water = context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER;
        BlockState state = this.defaultBlockState().setValue(WATERLOGGED, water);
        return state.canSurvive(context.getLevel(), context.getClickedPos()) ? state : null;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(COLOR, CANDLE, LIT, WATERLOGGED);
    }
}
