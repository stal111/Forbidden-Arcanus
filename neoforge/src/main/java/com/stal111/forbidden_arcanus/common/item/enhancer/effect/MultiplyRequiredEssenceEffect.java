package com.stal111.forbidden_arcanus.common.item.enhancer.effect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.stal111.forbidden_arcanus.common.essence.EssenceModifier;
import com.stal111.forbidden_arcanus.common.essence.EssenceType;
import com.stal111.forbidden_arcanus.common.item.enhancer.EnhancerTarget;

/**
 * @author stal111
 * @since 2023-02-19
 */
public record MultiplyRequiredEssenceEffect(EssenceType essenceType, double multiplier) implements ValueModifierEffect<Integer>, EssenceModifier {

    public static final MapCodec<MultiplyRequiredEssenceEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            EssenceType.CODEC.fieldOf("essence_type").forGetter(MultiplyRequiredEssenceEffect::essenceType),
            Codec.DOUBLE.fieldOf("multiplier").forGetter(MultiplyRequiredEssenceEffect::multiplier)
    ).apply(instance, MultiplyRequiredEssenceEffect::new));

    @Override
    public Integer getModifiedValue(Integer originalValue) {
        return (int) (originalValue * this.multiplier);
    }

    @Override
    public EssenceType getEssenceType() {
        return this.essenceType;
    }

    @Override
    public MapCodec<? extends EnhancerEffect> codec() {
        return CODEC;
    }

    @Override
    public EnhancerTarget target() {
        return EnhancerTarget.HEPHAESTUS_FORGE;
    }
}
