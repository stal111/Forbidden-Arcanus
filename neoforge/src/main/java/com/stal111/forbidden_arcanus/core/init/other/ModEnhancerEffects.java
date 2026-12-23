package com.stal111.forbidden_arcanus.core.init.other;

import com.mojang.serialization.MapCodec;
import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.common.item.enhancer.effect.*;
import com.stal111.forbidden_arcanus.core.registry.FARegistries;
import net.valhelsia.valhelsia_core.api.common.registry.helper.RegistryHelper;

import java.util.function.Supplier;

/**
 * @author stal111
 * @since 2023-02-19
 */
public class ModEnhancerEffects {

    public static final RegistryHelper<MapCodec<? extends EnhancerEffect>> HELPER = ForbiddenArcanus.REGISTRY_MANAGER.getHelper(FARegistries.ENHANCER_EFFECT);

    public static final Supplier<MapCodec<ConditionalEffect>> CONDITIONAL = HELPER.register("conditional", () -> ConditionalEffect.CODEC);
    public static final Supplier<MapCodec<MultiplyRequiredEssenceEffect>> MULTIPLY_REQUIRED_ESSENCE = HELPER.register("multiply_required_essence", () -> MultiplyRequiredEssenceEffect.CODEC);
    public static final Supplier<MapCodec<ModifyRequiredEssenceEffect>> MODIFY_REQUIRED_ESSENCE = HELPER.register("modify_required_essence", () -> ModifyRequiredEssenceEffect.CODEC);
    public static final Supplier<MapCodec<MultiplySoulDurationEffect>> MULTIPLY_SOUL_DURATION = HELPER.register("multiply_soul_duration", () -> MultiplySoulDurationEffect.CODEC);
    public static final Supplier<MapCodec<ReplaceEnhancerEffect>> REPLACE_ENHANCER = HELPER.register("replace_enhancer", () -> ReplaceEnhancerEffect.CODEC);
}
