package com.stal111.forbidden_arcanus.common.item.enhancer.effect;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.stal111.forbidden_arcanus.common.item.enhancer.EnhancerTarget;
import com.stal111.forbidden_arcanus.common.item.enhancer.condition.EffectCondition;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.stream.Stream;

public record ConditionalEffect(EnhancerEffect effect, List<EffectCondition> conditions) implements EnhancerEffect {

    public static final MapCodec<ConditionalEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            EnhancerEffect.CODEC.fieldOf("effect").forGetter(ConditionalEffect::effect),
            EffectCondition.DIRECT_CODEC.listOf().fieldOf("conditions").forGetter(ConditionalEffect::conditions)
    ).apply(instance, ConditionalEffect::new));

    public boolean checkConditions(Level level) {
        return this.conditions.stream().allMatch(condition -> condition.test(level));
    }

    @Override
    public Stream<EnhancerEffect> resolve(Level level) {
        return this.checkConditions(level) ? this.effect.resolve(level) : Stream.empty();
    }

    @Override
    public MapCodec<? extends EnhancerEffect> codec() {
        return CODEC;
    }

    @Override
    public EnhancerTarget target() {
        return this.effect.target();
    }
}
