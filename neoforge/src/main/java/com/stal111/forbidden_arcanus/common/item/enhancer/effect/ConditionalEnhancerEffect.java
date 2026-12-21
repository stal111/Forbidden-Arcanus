package com.stal111.forbidden_arcanus.common.item.enhancer.effect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.stal111.forbidden_arcanus.common.item.enhancer.condition.EffectCondition;
import net.minecraft.world.level.Level;

import java.util.List;

public record ConditionalEnhancerEffect<T extends EnhancerEffect>(T effect, List<EffectCondition> conditions) {

    public static final Codec<ConditionalEnhancerEffect<?>> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            EnhancerEffect.MAP_CODEC.forGetter(ConditionalEnhancerEffect::effect),
            EffectCondition.DIRECT_CODEC.listOf().optionalFieldOf("conditions", List.of()).forGetter(ConditionalEnhancerEffect::conditions)
    ).apply(instance, ConditionalEnhancerEffect::new));

    public static <T extends EnhancerEffect> ConditionalEnhancerEffect<T> of(T effect) {
        return new ConditionalEnhancerEffect<>(effect, List.of());
    }

    public static <T extends EnhancerEffect> ConditionalEnhancerEffect<T> of(T effect, List<EffectCondition> conditions) {
        return new ConditionalEnhancerEffect<>(effect, conditions);
    }

    public boolean checkConditions(Level level) {
        return false;
//        return this.conditions.stream().flatMap(Collection::stream).allMatch(condition -> condition.test(level));
    }
}
