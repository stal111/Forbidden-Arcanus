package com.stal111.forbidden_arcanus.common.item.modifier.effect;

import com.mojang.serialization.MapCodec;

public record KeepOnDeathEffect() implements ModifierEffect {

    public static final KeepOnDeathEffect INSTANCE = new KeepOnDeathEffect();
    public static final MapCodec<KeepOnDeathEffect> CODEC = MapCodec.unit(INSTANCE);

    @Override
    public MapCodec<? extends ModifierEffect> codec() {
        return CODEC;
    }
}
