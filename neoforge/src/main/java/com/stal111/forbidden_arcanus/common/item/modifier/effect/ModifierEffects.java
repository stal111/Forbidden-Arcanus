package com.stal111.forbidden_arcanus.common.item.modifier.effect;

import com.mojang.serialization.MapCodec;
import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.core.registry.FARegistries;
import net.valhelsia.valhelsia_core.api.common.registry.helper.RegistryHelper;

public class ModifierEffects {

    public static final RegistryHelper<MapCodec<? extends ModifierEffect>> HELPER = ForbiddenArcanus.REGISTRY_MANAGER.getHelper(FARegistries.ITEM_MODIFIER_EFFECT);

}
