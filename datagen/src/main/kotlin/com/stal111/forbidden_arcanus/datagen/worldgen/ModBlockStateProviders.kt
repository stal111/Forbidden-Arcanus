package com.stal111.forbidden_arcanus.datagen.worldgen

import com.stal111.forbidden_arcanus.common.world.BuiltInBlockStateProviders
import com.stal111.forbidden_arcanus.core.init.ModBlocks
import net.minecraft.data.worldgen.BootstrapContext
import net.minecraft.util.random.WeightedList
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider
import net.valhelsia.dataforge.RegistryDataProvider

object ModBlockStateProviders : RegistryDataProvider<BlockStateProvider> {
    override fun bootstrap(context: BootstrapContext<BlockStateProvider>) {
        context.register(
            BuiltInBlockStateProviders.METEORITE,
            WeightedStateProvider(
                WeightedList.builder<BlockState>()
                    .add(ModBlocks.DARKSTONE.get().defaultBlockState(), 3)
                    .add(ModBlocks.ASTERITE_DEBRIS.get().defaultBlockState(), 1),
            )
        )
        context.register(
            BuiltInBlockStateProviders.AURUM_LEAVES,
            WeightedStateProvider(
                WeightedList.builder<BlockState>()
                    .add(ModBlocks.AURUM_LEAVES.get().defaultBlockState(), 4)
                    .add(ModBlocks.NUGGETY_AURUM_LEAVES.get().defaultBlockState(), 1),
            )
        )
    }
}