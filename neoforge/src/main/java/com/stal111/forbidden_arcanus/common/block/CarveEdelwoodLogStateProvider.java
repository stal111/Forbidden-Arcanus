package com.stal111.forbidden_arcanus.common.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import org.jspecify.annotations.Nullable;

public record CarveEdelwoodLogStateProvider(Direction face) implements BlockStateProvider {

    public static final MapCodec<CarveEdelwoodLogStateProvider> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Direction.CODEC.fieldOf("face").forGetter(CarveEdelwoodLogStateProvider::face)
    ).apply(instance, CarveEdelwoodLogStateProvider::new));

    @Override
    public MapCodec<CarveEdelwoodLogStateProvider> codec() {
        return CODEC;
    }

    @Override
    public BlockState getState(LevelAccessor level, RandomSource random, BlockPos pos) {
        BlockState optional = this.getOptionalState(level, random, pos);

        return optional != null ? optional : level.getBlockState(pos);
    }

    @Override
    public @Nullable BlockState getOptionalState(LevelAccessor level, RandomSource random, BlockPos pos) {
        BlockState state = level.getBlockState(pos);

        if (!(state.getBlock() instanceof EdelwoodLogBlock)) {
            return null;
        }

        BooleanProperty carvedProperty = EdelwoodLogBlock.getCarvedProperty(state.getValue(EdelwoodLogBlock.AXIS), this.face);

        if (carvedProperty == null || state.getValue(carvedProperty)) {
            return null;
        }

        BlockState updated = state.setValue(carvedProperty, true);

        if (updated.getValue(EdelwoodLogBlock.LEAVES) && EdelwoodLogBlock.areAllSidesCarved(updated)) {
            updated = updated.setValue(EdelwoodLogBlock.LEAVES, false);
        }
        return updated;
    }
}
