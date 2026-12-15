package com.stal111.forbidden_arcanus.client.init;

import com.mojang.serialization.MapCodec;
import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.client.renderer.item.properties.EssenceFillPercentage;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.valhelsia.valhelsia_core.api.common.registry.helper.RegistryHelper;

import java.util.function.Supplier;

public class ModRangeSelectItemModelProperties {

    public static final RegistryHelper<MapCodec<? extends RangeSelectItemModelProperty>> HELPER = ForbiddenArcanus.MOD.getClientRegistryManager().getHelper(ClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE);

    public static final Supplier<MapCodec<EssenceFillPercentage>> ESSENCE_UTREM_JAR = HELPER.register("essence_fill_percentage", () -> EssenceFillPercentage.MAP_CODEC);

}
