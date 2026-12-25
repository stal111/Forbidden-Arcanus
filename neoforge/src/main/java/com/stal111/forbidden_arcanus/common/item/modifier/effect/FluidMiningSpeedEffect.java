package com.stal111.forbidden_arcanus.common.item.modifier.effect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.level.material.Fluid;

public record FluidMiningSpeedEffect(
        EquipmentSlotGroup slots,
        TagKey<Fluid> fluid,
        boolean ignoreSubmergedPenalty,
        boolean ignoreAirbornePenalty,
        float speedMultiplier
) implements ModifierEffect {

    public static final MapCodec<FluidMiningSpeedEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            EquipmentSlotGroup.CODEC.fieldOf("slots").forGetter(FluidMiningSpeedEffect::slots),
            TagKey.hashedCodec(Registries.FLUID).fieldOf("fluid").forGetter(FluidMiningSpeedEffect::fluid),
            Codec.BOOL.optionalFieldOf("ignore_submerged_penalty", true).forGetter(FluidMiningSpeedEffect::ignoreSubmergedPenalty),
            Codec.BOOL.optionalFieldOf("ignore_airborne_penalty", true).forGetter(FluidMiningSpeedEffect::ignoreAirbornePenalty),
            ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("speed_multiplier", 1.0F).forGetter(FluidMiningSpeedEffect::speedMultiplier)
    ).apply(instance, FluidMiningSpeedEffect::new));

    public static FluidMiningSpeedEffect fullSpeedIn(EquipmentSlotGroup slots, TagKey<Fluid> fluid) {
        return new FluidMiningSpeedEffect(slots, fluid, true, true, 1.0F);
    }

    @Override
    public MapCodec<? extends ModifierEffect> codec() {
        return CODEC;
    }
}
