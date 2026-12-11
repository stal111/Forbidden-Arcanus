package com.stal111.forbidden_arcanus.core.init;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.common.entity.darktrader.DarkTrader;
import com.stal111.forbidden_arcanus.common.entity.lostsoul.CorruptLostSoul;
import com.stal111.forbidden_arcanus.common.entity.lostsoul.EnchantedLostSoul;
import com.stal111.forbidden_arcanus.common.entity.lostsoul.LostSoul;
import com.stal111.forbidden_arcanus.common.entity.projectile.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.entity.vehicle.boat.ChestBoat;
import net.valhelsia.valhelsia_core.api.common.registry.RegistryEntry;
import net.valhelsia.valhelsia_core.api.common.registry.helper.EntityRegistryHelper;

/**
 * Mod Entities
 * Forbidden Arcanus - com.stal111.forbidden_arcanus.init.ModEntities
 *
 * @author stal111
 * @version 1.19 - 2.1.0
 */
public class ModEntities {

    public static final EntityRegistryHelper HELPER = ForbiddenArcanus.REGISTRY_MANAGER.getHelper(Registries.ENTITY_TYPE);

    public static final RegistryEntry<EntityType<?>, EntityType<EnergyBall>> ENERGY_BALL = HELPER.register("energy_ball", EntityType.Builder.<EnergyBall>of(EnergyBall::new, MobCategory.MISC).sized(1.0F, 1.0F).setTrackingRange(64));
    public static final RegistryEntry<EntityType<?>, EntityType<BoomArrow>> BOOM_ARROW = HELPER.register("boom_arrow", EntityType.Builder.<BoomArrow>of(BoomArrow::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20));
    public static final RegistryEntry<EntityType<?>, EntityType<DracoArcanusArrow>> DRACO_ARCANUS_ARROW = HELPER.register("draco_arcanus_arrow", EntityType.Builder.<DracoArcanusArrow>of(DracoArcanusArrow::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20));
    public static final RegistryEntry<EntityType<?>, EntityType<LightningBolt>> CRIMSON_LIGHTNING_BOLT = HELPER.register("crimson_lightning_bolt", EntityType.Builder.of(LightningBolt::new, MobCategory.MISC).sized(0.0F, 0.0F).setTrackingRange(16).updateInterval(Integer.MAX_VALUE));
    public static final RegistryEntry<EntityType<?>, EntityType<LostSoul>> LOST_SOUL = HELPER.register("lost_soul", EntityType.Builder.of(LostSoul::new, MobCategory.CREATURE).sized(0.35F, 0.6F).clientTrackingRange(8));
    public static final RegistryEntry<EntityType<?>, EntityType<CorruptLostSoul>> CORRUPT_LOST_SOUL = HELPER.register("corrupt_lost_soul", EntityType.Builder.of(CorruptLostSoul::new, MobCategory.CREATURE).sized(0.35F, 0.6F).clientTrackingRange(8));
    public static final RegistryEntry<EntityType<?>, EntityType<EnchantedLostSoul>> ENCHANTED_LOST_SOUL = HELPER.register("enchanted_lost_soul", EntityType.Builder.of(EnchantedLostSoul::new, MobCategory.CREATURE).sized(0.35F, 0.6F).clientTrackingRange(8));
    public static final RegistryEntry<EntityType<?>, EntityType<ThrownAurealBottle>> AUREAL_BOTTLE = HELPER.register("aureal_bottle", EntityType.Builder.<ThrownAurealBottle>of(ThrownAurealBottle::new, MobCategory.MISC).sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10));
    public static final RegistryEntry<EntityType<?>, EntityType<DarkTrader>> DARK_TRADER = HELPER.register("dark_trader", EntityType.Builder.of(DarkTrader::new, MobCategory.CREATURE).requiredFeatures().sized(0.35F, 0.6F).clientTrackingRange(8));
    public static final RegistryEntry<EntityType<?>, EntityType<AurealMissile>> AUREAL_MISSILE = HELPER.register("aureal_missile", EntityType.Builder.<AurealMissile>of(AurealMissile::new, MobCategory.MISC).sized(0.4F, 0.4F).clientTrackingRange(4).updateInterval(10));
    public static final RegistryEntry<EntityType<?>, EntityType<Boat>> AURUM_BOAT = HELPER.register("aurum_boat", EntityType.Builder.<Boat>of((entityType, level) -> new Boat(entityType, level, ModItems.AURUM_BOAT), MobCategory.MISC).noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10));
    public static final RegistryEntry<EntityType<?>, EntityType<ChestBoat>> AURUM_CHEST_BOAT = HELPER.register("aurum_chest_boat", EntityType.Builder.<ChestBoat>of((entityType, level) -> new ChestBoat(entityType, level, ModItems.AURUM_CHEST_BOAT), MobCategory.MISC).noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10));
    public static final RegistryEntry<EntityType<?>, EntityType<Boat>> EDELWOOD_BOAT = HELPER.register("edelwood_boat", EntityType.Builder.<Boat>of((entityType, level) -> new Boat(entityType, level, ModItems.EDELWOOD_BOAT), MobCategory.MISC).noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10));
    public static final RegistryEntry<EntityType<?>, EntityType<ChestBoat>> EDELWOOD_CHEST_BOAT = HELPER.register("edelwood_chest_boat", EntityType.Builder.<ChestBoat>of((entityType, level) -> new ChestBoat(entityType, level, ModItems.EDELWOOD_CHEST_BOAT), MobCategory.MISC).noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10));
    public static final RegistryEntry<EntityType<?>, EntityType<Boat>> FUNGYSS_BOAT = HELPER.register("fungyss_boat", EntityType.Builder.<Boat>of((entityType, level) -> new Boat(entityType, level, ModItems.FUNGYSS_BOAT), MobCategory.MISC).noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10));
    public static final RegistryEntry<EntityType<?>, EntityType<ChestBoat>> FUNGYSS_CHEST_BOAT = HELPER.register("fungyss_chest_boat", EntityType.Builder.<ChestBoat>of((entityType, level) -> new ChestBoat(entityType, level, ModItems.FUNGYSS_CHEST_BOAT), MobCategory.MISC).noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10));
}
