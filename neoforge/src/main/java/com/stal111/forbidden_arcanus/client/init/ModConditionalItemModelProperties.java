package com.stal111.forbidden_arcanus.client.init;

import com.mojang.serialization.MapCodec;
import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.client.renderer.item.properties.ToggleableActive;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.valhelsia.valhelsia_core.api.common.registry.helper.RegistryHelper;

import java.util.function.Supplier;

public class ModConditionalItemModelProperties {

    public static final RegistryHelper<MapCodec<? extends ConditionalItemModelProperty>> HELPER = ForbiddenArcanus.MOD.getClientRegistryManager().getHelper(ClientRegistries.CONDITIONAL_ITEM_MODEL_PROPERTY_TYPE);

    public static final Supplier<MapCodec<ToggleableActive>> ESSENCE_UTREM_JAR = HELPER.register("toggleable_active", () -> ToggleableActive.MAP_CODEC);

}
