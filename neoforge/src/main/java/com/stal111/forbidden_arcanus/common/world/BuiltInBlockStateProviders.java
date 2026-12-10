package com.stal111.forbidden_arcanus.common.world;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.valhelsia.valhelsia_core.api.common.util.ResourceKeyHelper;

public class BuiltInBlockStateProviders {

    public static final ResourceKeyHelper<BlockStateProvider> HELPER = ForbiddenArcanus.REGISTRY_MANAGER.createKeyHelper(Registries.BLOCK_STATE_PROVIDER);

    public static final ResourceKey<BlockStateProvider> METEORITE = HELPER.createKey("meteorite");
    public static final ResourceKey<BlockStateProvider> AURUM_LEAVES = HELPER.createKey("aurum_leaves");
}
