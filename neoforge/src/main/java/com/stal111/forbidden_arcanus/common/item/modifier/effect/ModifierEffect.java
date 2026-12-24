package com.stal111.forbidden_arcanus.common.item.modifier.effect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.stal111.forbidden_arcanus.core.registry.FARegistries;

import java.util.function.Function;

public interface ModifierEffect {

    Codec<ModifierEffect> CODEC = FARegistries.ITEM_MODIFIER_EFFECT_REGISTRY
            .byNameCodec()
            .dispatch(ModifierEffect::codec, Function.identity());

    MapCodec<? extends ModifierEffect> codec();
}
