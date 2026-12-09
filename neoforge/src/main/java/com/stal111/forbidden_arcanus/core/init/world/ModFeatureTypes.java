package com.stal111.forbidden_arcanus.core.init.world;

import com.mojang.serialization.MapCodec;
import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.common.world.feature.BigFungyssFeature;
import com.stal111.forbidden_arcanus.common.world.feature.EdelwoodFeature;
import com.stal111.forbidden_arcanus.common.world.feature.MegaFungyssFeature;
import com.stal111.forbidden_arcanus.common.world.feature.MeteoriteFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.valhelsia.valhelsia_core.api.common.registry.RegistryEntry;
import net.valhelsia.valhelsia_core.api.common.registry.helper.RegistryHelper;

/**
 * @author stal111
 */
public class ModFeatureTypes {

    public static final RegistryHelper<MapCodec<? extends Feature>> HELPER = ForbiddenArcanus.REGISTRY_MANAGER.getHelper(Registries.FEATURE_TYPE);

    public static final RegistryEntry<MapCodec<? extends Feature>, MapCodec<BigFungyssFeature>> BIG_FUNGYSS = HELPER.register("big_fungyss", () -> BigFungyssFeature.CODEC);
    public static final RegistryEntry<MapCodec<? extends Feature>, MapCodec<MegaFungyssFeature>> MEGA_FUNGYSS = HELPER.register("mega_fungyss", () -> MegaFungyssFeature.CODEC);
    public static final RegistryEntry<MapCodec<? extends Feature>, MapCodec<EdelwoodFeature>> EDELWOOD = HELPER.register("edelwood", () -> EdelwoodFeature.CODEC);
    public static final RegistryEntry<MapCodec<? extends Feature>, MapCodec<MeteoriteFeature>> METEORITE = HELPER.register("meteorite", () -> MeteoriteFeature.CODEC);

}