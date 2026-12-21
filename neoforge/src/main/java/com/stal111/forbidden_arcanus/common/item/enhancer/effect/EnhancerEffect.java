package com.stal111.forbidden_arcanus.common.item.enhancer.effect;

import com.mojang.serialization.MapCodec;
import com.stal111.forbidden_arcanus.common.item.enhancer.EnhancerTarget;
import com.stal111.forbidden_arcanus.core.registry.FARegistries;

import java.util.function.Function;

/**
 * @author stal111
 * @since 2023-02-18
 */
public interface EnhancerEffect {

    MapCodec<EnhancerEffect> MAP_CODEC = FARegistries.ENHANCER_EFFECT_REGISTRY.byNameCodec().dispatchMap(EnhancerEffect::codec, Function.identity());

    MapCodec<? extends EnhancerEffect> codec();

    EnhancerTarget target();
}
