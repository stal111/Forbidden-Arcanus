package com.stal111.forbidden_arcanus.common.item.modifier.effect;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.level.material.Fluid;

import java.util.Optional;

public record PeriodicHealEffect(
        EquipmentSlotGroup slots,
        float amount,
        int intervalTicks,
        Optional<TagKey<Fluid>> requiredEyeFluid
) implements ModifierEffect {

    public static final MapCodec<PeriodicHealEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            EquipmentSlotGroup.CODEC.fieldOf("slots").forGetter(PeriodicHealEffect::slots),
            ExtraCodecs.POSITIVE_FLOAT.fieldOf("amount").forGetter(PeriodicHealEffect::amount),
            ExtraCodecs.POSITIVE_INT.fieldOf("interval_ticks").forGetter(PeriodicHealEffect::intervalTicks),
            TagKey.hashedCodec(Registries.FLUID).optionalFieldOf("required_eye_fluid").forGetter(PeriodicHealEffect::requiredEyeFluid)
    ).apply(instance, PeriodicHealEffect::new));

    public static PeriodicHealEffect inFluid(EquipmentSlotGroup slots, float amount, int intervalTicks, TagKey<Fluid> fluid) {
        return new PeriodicHealEffect(slots, amount, intervalTicks, Optional.of(fluid));
    }

    @Override
    public MapCodec<? extends ModifierEffect> codec() {
        return CODEC;
    }
}
