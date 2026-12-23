package com.stal111.forbidden_arcanus.common.item.enhancer.effect;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.stal111.forbidden_arcanus.common.essence.EssenceModifier;
import com.stal111.forbidden_arcanus.common.essence.EssenceType;
import com.stal111.forbidden_arcanus.common.item.enhancer.EnhancerTarget;
import com.stal111.forbidden_arcanus.util.IntModifier;

/**
 * @author stal111
 * @since 2023-02-19
 */
public record ModifyRequiredEssenceEffect(EssenceType essenceType, IntModifier modifier) implements ValueModifierEffect<Integer>, EssenceModifier {

    public static final MapCodec<ModifyRequiredEssenceEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            EssenceType.CODEC.fieldOf("essence_type").forGetter(ModifyRequiredEssenceEffect::essenceType),
            IntModifier.MAP_CODEC.forGetter(ModifyRequiredEssenceEffect::modifier)
    ).apply(instance, ModifyRequiredEssenceEffect::new));

    public static ModifyRequiredEssenceEffect add(EssenceType type, int value) {
        return new ModifyRequiredEssenceEffect(type, new IntModifier.Add(value));
    }

    public static ModifyRequiredEssenceEffect multiply(EssenceType type, float value) {
        return new ModifyRequiredEssenceEffect(type, new IntModifier.Multiply(value));
    }

    public static ModifyRequiredEssenceEffect set(EssenceType type, int value) {
        return new ModifyRequiredEssenceEffect(type, new IntModifier.Set(value));
    }

    @Override
    public Integer getModifiedValue(Integer originalValue) {
        return this.modifier.apply(originalValue);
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
