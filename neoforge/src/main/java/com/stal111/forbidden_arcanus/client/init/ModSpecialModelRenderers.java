package com.stal111.forbidden_arcanus.client.init;

import com.mojang.serialization.MapCodec;
import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.client.renderer.special.EctoBlasterSpecialRenderer;
import com.stal111.forbidden_arcanus.client.renderer.special.EssenceUtremJarSpecialRenderer;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.valhelsia.valhelsia_core.api.common.registry.helper.RegistryHelper;

import java.util.function.Supplier;

public class ModSpecialModelRenderers {

    public static final RegistryHelper<MapCodec<? extends SpecialModelRenderer.Unbaked<?>>> HELPER = ForbiddenArcanus.MOD.getClientRegistryManager().getHelper(ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE);

    public static final Supplier<MapCodec<EssenceUtremJarSpecialRenderer.Unbaked>> ESSENCE_UTREM_JAR = HELPER.register("essence_utrem_jar", () -> EssenceUtremJarSpecialRenderer.Unbaked.MAP_CODEC);
    public static final Supplier<MapCodec<EctoBlasterSpecialRenderer.Unbaked>> ECTO_BLASTER = HELPER.register("ecto_blaster", () -> EctoBlasterSpecialRenderer.Unbaked.MAP_CODEC);

}
