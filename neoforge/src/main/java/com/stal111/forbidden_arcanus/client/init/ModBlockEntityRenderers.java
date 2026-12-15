package com.stal111.forbidden_arcanus.client.init;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.client.renderer.block.*;
import com.stal111.forbidden_arcanus.client.renderer.block.state.*;
import com.stal111.forbidden_arcanus.common.block.entity.BlackHoleBlockEntity;
import com.stal111.forbidden_arcanus.common.block.entity.EssenceStorageBlockEntity;
import com.stal111.forbidden_arcanus.common.block.entity.PedestalBlockEntity;
import com.stal111.forbidden_arcanus.common.block.entity.QuantumInjectorBlockEntity;
import com.stal111.forbidden_arcanus.common.block.entity.desk.ResearchDeskBlockEntity;
import com.stal111.forbidden_arcanus.common.block.entity.desk.WandDeskBlockEntity;
import com.stal111.forbidden_arcanus.common.block.entity.forge.HephaestusForgeBlockEntity;
import com.stal111.forbidden_arcanus.core.init.ModBlockEntities;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.valhelsia.valhelsia_core.api.client.registry.helper.BlockEntityRendererRegistryHelper;

import java.util.function.Supplier;

public class ModBlockEntityRenderers {

    public static final BlockEntityRendererRegistryHelper HELPER = ForbiddenArcanus.MOD.getClientRegistryManager().getHelper(ClientRegistries.BLOCK_ENTITY_RENDERER);

    public static final Supplier<BlockEntityRendererProvider<PedestalBlockEntity, PedestalRenderState>> PEDESTAL = HELPER.register(ModBlockEntities.PEDESTAL, PedestalRenderer::new);
    public static final Supplier<BlockEntityRendererProvider<BlackHoleBlockEntity, BlackHoleRenderState>> BLACK_HOLE = HELPER.register(ModBlockEntities.BLACK_HOLE, BlackHoleRenderer::new);
    public static final Supplier<BlockEntityRendererProvider<HephaestusForgeBlockEntity, HephaestusForgeRenderState>> HEPHAESTUS_FORGE = HELPER.register(ModBlockEntities.HEPHAESTUS_FORGE, HephaestusForgeRenderer::new);
    public static final Supplier<BlockEntityRendererProvider<ResearchDeskBlockEntity, ResearchDeskRenderState>> RESEARCH_DESK = HELPER.register(ModBlockEntities.RESEARCH_DESK, ResearchDeskRenderer::new);
    public static final Supplier<BlockEntityRendererProvider<WandDeskBlockEntity, WandDeskRenderState>> WAND_DESK = HELPER.register(ModBlockEntities.WAND_DESK, WandDeskRenderer::new);
    public static final Supplier<BlockEntityRendererProvider<QuantumInjectorBlockEntity, QuantumInjectorRenderState>> QUANTUM_INJECTOR = HELPER.register(ModBlockEntities.QUANTUM_INJECTOR, QuantumInjectorRenderer::new);
    public static final Supplier<BlockEntityRendererProvider<EssenceStorageBlockEntity, EssenceStorageRenderState>> ESSENCE_UTREM_JAR = HELPER.register(ModBlockEntities.ESSENCE_UTREM_JAR, _ -> new EssenceStorageRenderer());
    public static final Supplier<BlockEntityRendererProvider<EssenceStorageBlockEntity, EssenceStorageRenderState>> ESSENCE_CAULDRON = HELPER.register(ModBlockEntities.ESSENCE_CAULDRON, _ -> new EssenceStorageRenderer());

}
