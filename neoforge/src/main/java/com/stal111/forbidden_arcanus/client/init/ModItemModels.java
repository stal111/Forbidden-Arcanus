package com.stal111.forbidden_arcanus.client.init;

import com.mojang.serialization.MapCodec;
import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.client.renderer.item.WandItemModel;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.item.ItemModel;
import net.valhelsia.valhelsia_core.api.common.registry.helper.RegistryHelper;

import java.util.function.Supplier;

public class ModItemModels {

    public static final RegistryHelper<MapCodec<? extends ItemModel.Unbaked>> HELPER = ForbiddenArcanus.MOD.getClientRegistryManager().getHelper(ClientRegistries.ITEM_MODEL_TYPE);

    public static final Supplier<MapCodec<WandItemModel.Unbaked>> ESSENCE_UTREM_JAR = HELPER.register("wand", () -> WandItemModel.Unbaked.MAP_CODEC);

}
