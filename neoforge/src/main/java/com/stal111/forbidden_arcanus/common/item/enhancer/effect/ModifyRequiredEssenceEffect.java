package com.stal111.forbidden_arcanus.common.item.enhancer.effect;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.stal111.forbidden_arcanus.common.essence.EssenceModifier;
import com.stal111.forbidden_arcanus.common.essence.EssenceType;
import com.stal111.forbidden_arcanus.common.essence.EssenceTypePredicate;
import com.stal111.forbidden_arcanus.common.item.enhancer.EnhancerTarget;
import com.stal111.forbidden_arcanus.util.IntModifier;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;

/**
 * @author stal111
 * @since 2023-02-19
 */
public record ModifyRequiredEssenceEffect(EssenceTypePredicate essenceType, IntModifier modifier) implements EnhancerEffect, EssenceModifier {

    public static final MapCodec<ModifyRequiredEssenceEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            EssenceTypePredicate.CODEC.fieldOf("essence_type").forGetter(ModifyRequiredEssenceEffect::essenceType),
            IntModifier.MAP_CODEC.forGetter(ModifyRequiredEssenceEffect::modifier)
    ).apply(instance, ModifyRequiredEssenceEffect::new));

    public static ModifyRequiredEssenceEffect add(EssenceType type, int value) {
        return new ModifyRequiredEssenceEffect(EssenceTypePredicate.of(type), IntModifier.add(value));
    }

    public static ModifyRequiredEssenceEffect add(EssenceType type, Holder<ContextIntProvider> value) {
        return new ModifyRequiredEssenceEffect(EssenceTypePredicate.of(type), IntModifier.add(value));
    }

    public static ModifyRequiredEssenceEffect multiply(EssenceType type, float value) {
        return new ModifyRequiredEssenceEffect(EssenceTypePredicate.of(type), IntModifier.multiply(value));
    }

    public static ModifyRequiredEssenceEffect multiply(EssenceType type, Holder<ContextFloatProvider> value) {
        return new ModifyRequiredEssenceEffect(EssenceTypePredicate.of(type), IntModifier.multiply(value));
    }

    public static ModifyRequiredEssenceEffect set(EssenceType type, int value) {
        return new ModifyRequiredEssenceEffect(EssenceTypePredicate.of(type), IntModifier.set(value));
    }

    public static ModifyRequiredEssenceEffect set(EssenceType type, Holder<ContextIntProvider> value) {
        return new ModifyRequiredEssenceEffect(EssenceTypePredicate.of(type), IntModifier.set(value));
    }

    public static ModifyRequiredEssenceEffect setAll(int value) {
        return new ModifyRequiredEssenceEffect(EssenceTypePredicate.ALL, IntModifier.set(value));
    }

    @Override
    public boolean matches(EssenceType essenceType) {
        return this.essenceType.test(essenceType);
    }

    @Override
    public int modify(int originalValue, LootContext context) {
        return Math.max(0, this.modifier.apply(originalValue, context));
    }

    @Override
    public int getPriority() {
        return this.modifier.type().ordinal();
    }

    @Override
    public MapCodec<? extends EnhancerEffect> codec() {
        return CODEC;
    }

    @Override
    public EnhancerTarget target() {
        return EnhancerTarget.HEPHAESTUS_FORGE;
    }

    @Override
    public void validate(ValidationContext context) {
        this.modifier.validate(context);
    }
}
