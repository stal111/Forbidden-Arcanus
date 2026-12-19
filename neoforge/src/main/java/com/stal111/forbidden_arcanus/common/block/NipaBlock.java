package com.stal111.forbidden_arcanus.common.block;

import com.mojang.serialization.MapCodec;
import com.stal111.forbidden_arcanus.common.block.entity.NipaBlockEntity;
import com.stal111.forbidden_arcanus.common.block.properties.ModBlockStateProperties;
import com.stal111.forbidden_arcanus.core.init.ModBlockEntities;
import com.stal111.forbidden_arcanus.core.init.ModItems;
import com.stal111.forbidden_arcanus.core.init.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class NipaBlock extends BushBlock implements EntityBlock {

    public static final MapCodec<NipaBlock> CODEC = simpleCodec(NipaBlock::new);
    public static final BooleanProperty SPECK = ModBlockStateProperties.SPECK;

    private static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 11.0D, 14.0D);

    public NipaBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.getStateDefinition().any().setValue(SPECK, false));
    }

    @Override
    protected @NotNull MapCodec<? extends BushBlock> codec() {
        return CODEC;
    }

    @Override
    protected @NotNull VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return SHAPE;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        return new NipaBlockEntity(pos, state);
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Player player, @NotNull BlockHitResult result) {
        if (state.getValue(SPECK) && level.getBlockEntity(pos) instanceof NipaBlockEntity blockEntity) {
            if (!level.isClientSide()) {
                this.harvestSpeck(state, level, pos, blockEntity);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        return super.useWithoutItem(state, level, pos, player, result);
    }

    @Override
    protected void onRemove(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && state.getValue(SPECK) && level.getBlockEntity(pos) instanceof NipaBlockEntity blockEntity) {
            dropSpeck(level, pos, blockEntity);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected void neighborChanged(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Block block, @NotNull BlockPos fromPos, boolean movedByPiston) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof NipaBlockEntity blockEntity) {
            int power = level.getBestNeighborSignal(pos);
            if (state.getValue(SPECK) && blockEntity.getCachedPower() != power && power != 0) {
                this.harvestSpeck(state, level, pos, blockEntity);
            }
            blockEntity.setCachedPower(power);
        }
        super.neighborChanged(state, level, pos, block, fromPos, movedByPiston);
    }

    @Override
    public void animateTick(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull RandomSource random) {
        if (random.nextInt(3) != 0) {
            return;
        }
        double x = pos.getX() + 0.5D + (random.nextDouble() - 0.5D) * 0.8D;
        double y = pos.getY() + 0.1D + random.nextFloat() / 2.5D;
        double z = pos.getZ() + 0.5D + (random.nextDouble() - 0.5D) * 0.8D;
        level.addParticle(ModParticles.AUREAL_MOTE.get(), x, y, z, 0.0D, (random.nextFloat() - 0.4D) * 0.1D, 0.0D);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> blockEntityType) {
        if (level.isClientSide()) {
            return state.getValue(SPECK) ? BaseEntityBlock.createTickerHelper(blockEntityType, ModBlockEntities.NIPA.get(), NipaBlockEntity::clientTick) : null;
        }
        return BaseEntityBlock.createTickerHelper(blockEntityType, ModBlockEntities.NIPA.get(), NipaBlockEntity::serverTick);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SPECK);
    }

    private void harvestSpeck(BlockState state, Level level, BlockPos pos, NipaBlockEntity blockEntity) {
        dropSpeck(level, pos, blockEntity);
        level.setBlockAndUpdate(pos, state.setValue(SPECK, false));
        blockEntity.resetSpeckHeight();
    }

    private static void dropSpeck(Level level, BlockPos pos, NipaBlockEntity blockEntity) {
        level.addFreshEntity(new ItemEntity(level, pos.getX() + 0.5D, pos.getY() + blockEntity.getSpeckHeight(), pos.getZ() + 0.5D, new ItemStack(ModItems.ARCANE_CRYSTAL_DUST_SPECK.get())));
    }
}
