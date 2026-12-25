package com.stal111.forbidden_arcanus.common.item.modifier.effect;

import com.mojang.serialization.MapCodec;
import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.core.registry.FARegistries;
import net.valhelsia.valhelsia_core.api.common.registry.helper.RegistryHelper;

import java.util.function.Supplier;

public class ModifierEffects {

    public static final RegistryHelper<MapCodec<? extends ModifierEffect>> HELPER = ForbiddenArcanus.REGISTRY_MANAGER.getHelper(FARegistries.ITEM_MODIFIER_EFFECT);

    public static final Supplier<MapCodec<UnbreakableEffect>> UNBREAKABLE = HELPER.register("unbreakable", () -> UnbreakableEffect.CODEC);
    public static final Supplier<MapCodec<AutoSmeltEffect>> AUTO_SMELT = HELPER.register("auto_smelt", () -> AutoSmeltEffect.CODEC);
    public static final Supplier<MapCodec<ItemMagnetEffect>> ITEM_MAGNET = HELPER.register("item_magnet", () -> ItemMagnetEffect.CODEC);
    public static final Supplier<MapCodec<PeriodicHealEffect>> PERIODIC_HEAL = HELPER.register("periodic_heal", () -> PeriodicHealEffect.CODEC);
    public static final Supplier<MapCodec<FluidMiningSpeedEffect>> FLUID_MINING_SPEED = HELPER.register("fluid_mining_speed", () -> FluidMiningSpeedEffect.CODEC);
    public static final Supplier<MapCodec<KeepOnDeathEffect>> KEEP_ON_DEATH = HELPER.register("keep_on_death", () -> KeepOnDeathEffect.CODEC);
    public static final Supplier<MapCodec<AreaMiningEffect>> AREA_MINING = HELPER.register("area_mining", () -> AreaMiningEffect.CODEC);
}
