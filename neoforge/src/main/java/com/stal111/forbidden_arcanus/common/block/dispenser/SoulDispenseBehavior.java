package com.stal111.forbidden_arcanus.common.block.dispenser;

import com.mojang.serialization.MapCodec;
import com.stal111.forbidden_arcanus.core.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;

public class SoulDispenseBehavior implements DispenseBehavior {

    public static final SoulDispenseBehavior INSTANCE = new SoulDispenseBehavior();
    public static final MapCodec<SoulDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);

    @Override
    public DispenseResult execute(BlockSource source, ItemStack dispensed) {
        ServerLevel level = source.level();
        BlockPos pos = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
        BlockState state = level.getBlockState(pos);

        if (state.is(ModBlocks.SOULLESS_SAND.get())) {
            dispensed.shrink(1);

            level.setBlockAndUpdate(pos, Blocks.SOUL_SAND.defaultBlockState());
            level.levelEvent(null, LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(state));

            return DispenseResult.success(dispensed);
        }

        return DispenseResult.failure();
    }

    @Override
    public MapCodec<? extends DispenseBehavior> codec() {
        return MAP_CODEC;
    }
}
