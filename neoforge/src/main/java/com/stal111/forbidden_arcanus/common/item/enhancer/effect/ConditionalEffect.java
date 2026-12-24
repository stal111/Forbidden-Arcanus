package com.stal111.forbidden_arcanus.common.item.enhancer.effect;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.stal111.forbidden_arcanus.common.item.enhancer.EnhancerTarget;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.stream.Stream;

public record ConditionalEffect(EnhancerEffect effect, Holder<LootItemCondition> requirements) implements EnhancerEffect {

    public static final MapCodec<ConditionalEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            EnhancerEffect.CODEC.fieldOf("effect").forGetter(ConditionalEffect::effect),
            LootItemCondition.CODEC.fieldOf("requirements").forGetter(ConditionalEffect::requirements)
    ).apply(instance, ConditionalEffect::new));

    public boolean checkConditions(LootContext context) {
        return this.requirements.value().test(context);
    }

    @Override
    public Stream<EnhancerEffect> resolve(LootContext context) {
        return this.checkConditions(context) ? this.effect.resolve(context) : Stream.empty();
    }

    @Override
    public MapCodec<? extends EnhancerEffect> codec() {
        return CODEC;
    }

    @Override
    public EnhancerTarget target() {
        return this.effect.target();
    }

    @Override
    public void validate(ValidationContext context) {
        Validatable.validateConditionHolder(context, "requirements", this.requirements);
        Validatable.validate(context, "effect", this.effect);
    }
}
