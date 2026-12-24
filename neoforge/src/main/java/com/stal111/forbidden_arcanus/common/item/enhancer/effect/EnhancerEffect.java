package com.stal111.forbidden_arcanus.common.item.enhancer.effect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.stal111.forbidden_arcanus.common.item.enhancer.EnhancerTarget;
import com.stal111.forbidden_arcanus.core.registry.FARegistries;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContext;

import java.util.function.Function;
import java.util.stream.Stream;

/**
 * @author stal111
 * @since 2023-02-18
 */
public interface EnhancerEffect extends Validatable {

    Codec<EnhancerEffect> CODEC = FARegistries.ENHANCER_EFFECT_REGISTRY.byNameCodec().dispatch(EnhancerEffect::codec, Function.identity());
    MapCodec<? extends EnhancerEffect> codec();

    EnhancerTarget target();

    default Stream<EnhancerEffect> resolve(LootContext context) {
        return Stream.of(this);
    }

    @Override
    default void validate(ValidationContext context) {
    }
}
