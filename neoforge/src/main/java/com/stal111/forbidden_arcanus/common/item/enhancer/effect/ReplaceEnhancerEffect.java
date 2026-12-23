package com.stal111.forbidden_arcanus.common.item.enhancer.effect;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.stal111.forbidden_arcanus.common.item.enhancer.EnhancerTarget;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;

import java.util.Optional;

public record ReplaceEnhancerEffect(Optional<ItemStackTemplate> replacement) implements EnhancerEffect {

    public static final MapCodec<ReplaceEnhancerEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ItemStackTemplate.CODEC.optionalFieldOf("replacement").forGetter(ReplaceEnhancerEffect::replacement)
    ).apply(instance, ReplaceEnhancerEffect::new));

    public static ReplaceEnhancerEffect consume() {
        return new ReplaceEnhancerEffect(Optional.empty());
    }

    public static ReplaceEnhancerEffect replaceWith(Item item) {
        return new ReplaceEnhancerEffect(Optional.of(new ItemStackTemplate(item)));
    }

    public ItemStack createReplacement() {
        return this.replacement.map(ItemStackTemplate::create).orElse(ItemStack.EMPTY);
    }

    @Override
    public MapCodec<? extends EnhancerEffect> codec() {
        return CODEC;
    }

    @Override
    public EnhancerTarget target() {
        return EnhancerTarget.HEPHAESTUS_FORGE;
    }
}
