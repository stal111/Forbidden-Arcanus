package com.stal111.forbidden_arcanus.common.item.enhancer.effect;

import com.mojang.serialization.MapCodec;
import com.stal111.forbidden_arcanus.common.item.enhancer.EnhancerTarget;
import com.stal111.forbidden_arcanus.util.IntModifier;

/**
 * @author stal111
 */
public record ModifyEctoplasmDurationEffect(IntModifier modifier) implements EnhancerEffect {

    public static final MapCodec<ModifyEctoplasmDurationEffect> CODEC = IntModifier.MAP_CODEC.xmap(ModifyEctoplasmDurationEffect::new, ModifyEctoplasmDurationEffect::modifier);

    @Override
    public MapCodec<? extends EnhancerEffect> codec() {
        return CODEC;
    }

    @Override
    public EnhancerTarget target() {
        return EnhancerTarget.CLIBANO;
    }
}
