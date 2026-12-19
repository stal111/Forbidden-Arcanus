package com.stal111.forbidden_arcanus.common.block;

import com.stal111.forbidden_arcanus.common.block.properties.ModBlockStateProperties;
import com.stal111.forbidden_arcanus.core.init.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;

public class RunicChiseledPolishedDarkstone extends Block {

    public static final BooleanProperty ACTIVATED = ModBlockStateProperties.ACTIVATED;

    public RunicChiseledPolishedDarkstone(Properties properties) {
        super(properties);
        this.registerDefaultState(this.getStateDefinition().any().setValue(ACTIVATED, false));
    }

    @Override
    protected @NotNull ItemInteractionResult useItemOn(@NotNull ItemStack stack, @NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Player player, @NotNull InteractionHand hand, @NotNull BlockHitResult hitResult) {
        if (!stack.is(ModItems.ARCANE_CRYSTAL.get()) || state.getValue(ACTIVATED)) {
            return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
        }
        if (level.isClientSide()) {
            for (int i = 0; i < 15; i++) {
                int j = level.getRandom().nextInt(2) * 2 - 1;
                int k = level.getRandom().nextInt(2) * 2 - 1;
                level.addParticle(ParticleTypes.END_ROD, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                        level.getRandom().nextFloat() * j, (level.getRandom().nextFloat() - 0.5D) * 0.2D, level.getRandom().nextFloat() * k);
            }
            return ItemInteractionResult.SUCCESS;
        }
        level.setBlockAndUpdate(pos, state.setValue(ACTIVATED, true));
        stack.consume(1, player);
        return ItemInteractionResult.CONSUME;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ACTIVATED);
    }
}
