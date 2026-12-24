package com.stal111.forbidden_arcanus.common.item.modifier.effect;

import com.mojang.serialization.MapCodec;

public record UnbreakableEffect() implements ModifierEffect {

    public static final UnbreakableEffect INSTANCE = new UnbreakableEffect();
    public static final MapCodec<UnbreakableEffect> CODEC = MapCodec.unit(INSTANCE);

    @Override
    public MapCodec<? extends ModifierEffect> codec() {
        return CODEC;
    }
}
