package com.stal111.forbidden_arcanus.common.item.enhancer.effect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.stal111.forbidden_arcanus.common.item.enhancer.EnhancerTarget;

/**
 * @author stal111
 * @since 02.03.2024
 */
public record MultiplySoulDurationEffect(double multiplier) implements ValueModifierEffect<Integer> {

    public static final MapCodec<MultiplySoulDurationEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.doubleRange(0.0D, 10.0D).fieldOf("multiplier").forGetter(MultiplySoulDurationEffect::multiplier)
    ).apply(instance, MultiplySoulDurationEffect::new));

    @Override
    public Integer getModifiedValue(Integer originalValue) {
        return (int) (originalValue * this.multiplier);
    }

    @Override
    public MapCodec<? extends EnhancerEffect> codec() {
        return CODEC;
    }

    @Override
    public EnhancerTarget target() {
        return EnhancerTarget.CLIBANO;
    }
}
