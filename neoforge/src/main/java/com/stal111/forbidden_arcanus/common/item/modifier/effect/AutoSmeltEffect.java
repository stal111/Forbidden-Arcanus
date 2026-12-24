package com.stal111.forbidden_arcanus.common.item.modifier.effect;

import com.mojang.serialization.MapCodec;

public record AutoSmeltEffect() implements ModifierEffect {

    public static final AutoSmeltEffect INSTANCE = new AutoSmeltEffect();
    public static final MapCodec<AutoSmeltEffect> CODEC = MapCodec.unit(INSTANCE);

    @Override
    public MapCodec<? extends ModifierEffect> codec() {
        return CODEC;
    }
}
