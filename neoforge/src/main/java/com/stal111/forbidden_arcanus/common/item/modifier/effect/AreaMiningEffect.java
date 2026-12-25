package com.stal111.forbidden_arcanus.common.item.modifier.effect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

public record AreaMiningEffect(int radius, boolean matchSameBlock, boolean disableWhenSneaking) implements ModifierEffect {

    public static final int MAX_RADIUS = 3;

    public static final MapCodec<AreaMiningEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.intRange(1, MAX_RADIUS).fieldOf("radius").forGetter(AreaMiningEffect::radius),
            Codec.BOOL.optionalFieldOf("match_same_block", true).forGetter(AreaMiningEffect::matchSameBlock),
            Codec.BOOL.optionalFieldOf("disable_when_sneaking", true).forGetter(AreaMiningEffect::disableWhenSneaking)
    ).apply(instance, AreaMiningEffect::new));

    public static AreaMiningEffect area3x3() {
        return new AreaMiningEffect(1, true, true);
    }

    public boolean matchesBlock(BlockGetter level, BlockPos candidatePos, BlockState centerState, BlockState candidateState) {
        if (candidateState.isAir() || candidateState.getDestroySpeed(level, candidatePos) < 0.0F) {
            return false;
        }
        return !this.matchSameBlock || candidateState.is(centerState.getBlock());
    }

    @Override
    public MapCodec<? extends ModifierEffect> codec() {
        return CODEC;
    }
}
