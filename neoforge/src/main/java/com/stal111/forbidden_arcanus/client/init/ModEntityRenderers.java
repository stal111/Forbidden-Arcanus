package com.stal111.forbidden_arcanus.client.init;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.client.model.FAModelLayers;
import com.stal111.forbidden_arcanus.client.renderer.entity.*;
import com.stal111.forbidden_arcanus.common.entity.darktrader.DarkTrader;
import com.stal111.forbidden_arcanus.common.entity.lostsoul.AbstractLostSoul;
import com.stal111.forbidden_arcanus.common.entity.projectile.*;
import com.stal111.forbidden_arcanus.core.init.ModEntities;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.valhelsia.valhelsia_core.api.client.registry.helper.EntityRendererRegistryHelper;

import java.util.function.Supplier;

public class ModEntityRenderers {

    public static final EntityRendererRegistryHelper HELPER = ForbiddenArcanus.MOD.getClientRegistryManager().getHelper(ClientRegistries.ENTITY_RENDERER);

    public static final Supplier<EntityRendererProvider<BoomArrow>> BOOM_ARROW = HELPER.register(ModEntities.BOOM_ARROW, BoomArrowRenderer::new);
    public static final Supplier<EntityRendererProvider<DracoArcanusArrow>> DRACO_ARCANUS_ARROW = HELPER.register(ModEntities.DRACO_ARCANUS_ARROW, DracoArcanusArrowRenderer::new);
    public static final Supplier<EntityRendererProvider<EnergyBall>> ENERGY_BALL = HELPER.register(ModEntities.ENERGY_BALL, EnergyBallRenderer::new);
    public static final Supplier<EntityRendererProvider<LightningBolt>> CRIMSON_LIGHTNING_BOLT = HELPER.register(ModEntities.CRIMSON_LIGHTNING_BOLT, CrimsonLightningBoltRenderer::new);
    public static final Supplier<EntityRendererProvider<AbstractLostSoul>> LOST_SOUL = HELPER.register(ModEntities.LOST_SOUL, context -> new LostSoulRenderer(context, ForbiddenArcanus.identifier("textures/entity/lost_soul/lost_soul.png")));
    public static final Supplier<EntityRendererProvider<AbstractLostSoul>> CORRUPT_LOST_SOUL = HELPER.register(ModEntities.CORRUPT_LOST_SOUL, context -> new LostSoulRenderer(context, ForbiddenArcanus.identifier("textures/entity/lost_soul/corrupt_lost_soul.png")));
    public static final Supplier<EntityRendererProvider<AbstractLostSoul>> ENCHANTED_LOST_SOUL = HELPER.register(ModEntities.ENCHANTED_LOST_SOUL, context -> new LostSoulRenderer(context, ForbiddenArcanus.identifier("textures/entity/lost_soul/enchanted_lost_soul.png")));
    public static final Supplier<EntityRendererProvider<ThrownAurealBottle>> THROWN_AUREAL_BOTTLE = HELPER.register(ModEntities.AUREAL_BOTTLE, ThrownItemRenderer::new);
    public static final Supplier<EntityRendererProvider<DarkTrader>> DARK_TRADER = HELPER.register(ModEntities.DARK_TRADER, DarkTraderRenderer::new);
    public static final Supplier<EntityRendererProvider<AurealMissile>> AUREAL_MISSILE = HELPER.register(ModEntities.AUREAL_MISSILE, AurealMissileRenderer::new);
    public static final Supplier<EntityRendererProvider<AbstractBoat>> AURUM_BOAT = HELPER.register(ModEntities.AURUM_BOAT, context -> new BoatRenderer(context, FAModelLayers.AURUM_BOAT));
    public static final Supplier<EntityRendererProvider<AbstractBoat>> AURUM_CHEST_BOAT = HELPER.register(ModEntities.AURUM_CHEST_BOAT, context -> new BoatRenderer(context, FAModelLayers.AURUM_CHEST_BOAT));
    public static final Supplier<EntityRendererProvider<AbstractBoat>> EDELWOOD_BOAT = HELPER.register(ModEntities.EDELWOOD_BOAT, context -> new BoatRenderer(context, FAModelLayers.EDELWOOD_BOAT));
    public static final Supplier<EntityRendererProvider<AbstractBoat>> EDELWOOD_CHEST_BOAT = HELPER.register(ModEntities.EDELWOOD_CHEST_BOAT, context -> new BoatRenderer(context, FAModelLayers.EDELWOOD_CHEST_BOAT));

}
