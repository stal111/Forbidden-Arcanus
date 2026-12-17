package com.stal111.forbidden_arcanus.core.init.world;

import com.mojang.serialization.MapCodec;
import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.common.block.CarveEdelwoodLogStateProvider;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.valhelsia.valhelsia_core.api.common.registry.RegistryEntry;
import net.valhelsia.valhelsia_core.api.common.registry.helper.RegistryHelper;

public class ModBlockStateProviderTypes {

    public static final RegistryHelper<MapCodec<? extends BlockStateProvider>> HELPER = ForbiddenArcanus.REGISTRY_MANAGER.getHelper(Registries.BLOCK_STATE_PROVIDER_TYPE);

    public static final RegistryEntry<MapCodec<? extends BlockStateProvider>, MapCodec<CarveEdelwoodLogStateProvider>> CARVE_EDELWOOD_LOG = HELPER.register("carve_edelwood_log", () -> CarveEdelwoodLogStateProvider.CODEC);
}
