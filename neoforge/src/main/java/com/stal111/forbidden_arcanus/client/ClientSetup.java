package com.stal111.forbidden_arcanus.client;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.client.gui.label.*;
import com.stal111.forbidden_arcanus.client.gui.overlay.AurealMeterOverlay;
import com.stal111.forbidden_arcanus.client.gui.overlay.FlyingLabelOverlay;
import com.stal111.forbidden_arcanus.client.gui.overlay.WandIndicatorLayer;
import com.stal111.forbidden_arcanus.client.renderer.EssenceBox;
import com.stal111.forbidden_arcanus.client.renderer.gizmo.ArcaneScanRingGizmo;
import com.stal111.forbidden_arcanus.client.renderer.gizmo.MultiblockHintGizmo;
import com.stal111.forbidden_arcanus.client.renderer.gizmo.MultiblockHintRenderer;
import com.stal111.forbidden_arcanus.client.tooltip.CapacityBucketTooltip;
import com.stal111.forbidden_arcanus.client.tooltip.ClientCapacityBucketTooltip;
import com.stal111.forbidden_arcanus.client.tooltip.ClientWandStatsTooltip;
import com.stal111.forbidden_arcanus.common.block.pattern.MultiblockHints;
import com.stal111.forbidden_arcanus.common.block.skull.ObsidianSkullType;
import com.stal111.forbidden_arcanus.common.item.wand.WandStats;
import net.minecraft.client.model.object.skull.SkullModel;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.valhelsia.valhelsia_core.api.client.ClientSetupHelper;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static com.stal111.forbidden_arcanus.client.model.FAModelLayers.DETAILED_OBSIDIAN_SKULL;
import static com.stal111.forbidden_arcanus.client.model.FAModelLayers.OBSIDIAN_SKULL;

/**
 * @author stal111
 * @since 2021-02-13
 */
public class ClientSetup {

    public static final List<FlyingLabel<?>> FLYING_LABELS = new CopyOnWriteArrayList<>();

    public ClientSetup(ClientSetupHelper helper, IEventBus modEventBus) {
        for (ObsidianSkullType type : ObsidianSkullType.values()) {
            helper.registerSkullModel(type, (modelSet) -> new SkullModel(modelSet.bakeLayer(type.hasDetailedModel() ? DETAILED_OBSIDIAN_SKULL : OBSIDIAN_SKULL)), type.getTexture().texturePath());
        }

        modEventBus.addListener(this::onClientSetup);
        //modEventBus.addListener(this::onTextureStitch);
        modEventBus.addListener(this::onRegisterGuiOverlays);
        modEventBus.addListener(this::onRegisterTooltipComponents);

        if (ModList.get().isLoaded("ponder")) {
//            ForbiddenArcanusPonderPlugin.register();
        }
    }

    @SubscribeEvent
    public void onClientSetup(FMLClientSetupEvent event) {
        this.registerCosmetics();

        event.enqueueWork(() -> {
            //TODO
            //ItemProperties.register(ModItems.FORBIDDENMICON.get(), new ResourceLocation("open"), (stack, world, entity) -> entity != null && ForbiddenmiconItem.isOpen(stack) ? 1.0F : 0.0F);
//
//            ItemProperties.register(ModItems.AUREAL_TANK.get(), ForbiddenArcanus.location("amount"), ESSENCE_AMOUNT_PROPERTY_FUNCTION);
//            ItemProperties.register(ModItems.AUREAL_TANK.get(), ForbiddenArcanus.location("max"), (stack, level, entity, seed) -> {
//                return EssenceHelper.getEssenceStorage(stack).map(essenceStorage -> essenceStorage.limit() == AurealTankItem.MAX_CAPACITY ? 1.0F : 0.0F).orElse(0.0F);
//            });
        });

        FLYING_LABELS.add(new EssenceStorageFlyingLabel());
        FLYING_LABELS.add(new QuantumCatcherFlyingLabel());
        FLYING_LABELS.add(new PedestalFlyingLabel());
        FLYING_LABELS.add(new EssenceCauldronFlyingLabel());

        MultiblockHintRenderer multiblockHintRenderer = new MultiblockHintRenderer(ArcaneScanRingGizmo::emit, MultiblockHintGizmo.RISING_MOTES);
        MultiblockHints.setRenderer(multiblockHintRenderer);
        NeoForge.EVENT_BUS.addListener(multiblockHintRenderer::onClientTick);

        FLYING_LABELS.add(new MultiblockFlyingLabel(multiblockHintRenderer));
    }

    private void registerCosmetics() {
//        var source = new FACosmeticsSource(ForbiddenArcanus.MOD_ID);
//
//        CosmeticsRegistry.addSource(source);
//
//        CosmeticsRegistry.registerType(source, CosmeticType.builder(CosmeticsCategory.BACK, DracoAurumWingsModel::new)
//                .exactName("draco_aurum_wings")
//                .elytraModifier(CancelRenderingModifier.INSTANCE));
//        CosmeticsRegistry.registerType(source, CosmeticType.builder(CosmeticsCategory.HAT, DracoAurumHeadModel::new)
//                .exactName("draco_aurum_head"));
    }

    @SubscribeEvent
    public void onRegisterGuiOverlays(RegisterHudLayersEvent event) {
        event.registerAbove(VanillaHudLayers.EXPERIENCE_LEVEL, ForbiddenArcanus.identifier("aureal_meter"), new AurealMeterOverlay());
        event.registerAbove(VanillaHudLayers.EXPERIENCE_LEVEL, ForbiddenArcanus.identifier("flying_label"), new FlyingLabelOverlay());
        event.registerAbove(VanillaHudLayers.CROSSHAIR, ForbiddenArcanus.identifier("wand_indicator"), new WandIndicatorLayer());
    }

    @SubscribeEvent
    public void onRegisterTooltipComponents(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(CapacityBucketTooltip.class, ClientCapacityBucketTooltip::new);
        event.register(WandStats.class, ClientWandStatsTooltip::new);
    }

    @SubscribeEvent
    public void onAddClientReloadListeners(AddClientReloadListenersEvent event) {
        event.addListener(ForbiddenArcanus.identifier("essence_box_cache"), (ResourceManagerReloadListener) _ -> EssenceBox.clearCache());
    }
}
