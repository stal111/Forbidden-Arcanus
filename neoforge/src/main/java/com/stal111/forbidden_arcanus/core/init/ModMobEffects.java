package com.stal111.forbidden_arcanus.core.init;

import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import com.stal111.forbidden_arcanus.common.effect.DarkenedEffect;
import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.common.effect.SpectralEyeEffect;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.valhelsia.valhelsia_core.api.common.registry.RegistryEntry;
import net.valhelsia.valhelsia_core.api.common.registry.helper.MappedRegistryHelper;

/**
 * @author stal111
 */
public class ModMobEffects {

    public static final MappedRegistryHelper<MobEffect> HELPER = ForbiddenArcanus.REGISTRY_MANAGER.getHelper(Registries.MOB_EFFECT);

    public static final RegistryEntry<MobEffect, SpectralEyeEffect> SPECTRAL_VISION = HELPER.register("spectral_vision", () -> new SpectralEyeEffect(MobEffectCategory.BENEFICIAL, 745784));

    public static final RegistryEntry<MobEffect, DarkenedEffect> DARKENED = HELPER.register("darkened", () -> (DarkenedEffect) new DarkenedEffect(MobEffectCategory.HARMFUL, 74578).addAttributeModifier(Attributes.MOVEMENT_SPEED, ForbiddenArcanus.location("effect.darkened"), -0.15F, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
}
