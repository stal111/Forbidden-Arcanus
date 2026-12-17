package com.stal111.forbidden_arcanus.common.block.dispenser;

import com.mojang.serialization.MapCodec;
import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.valhelsia.valhelsia_core.api.common.registry.helper.RegistryHelper;

import java.util.function.Supplier;

public class FADispenseBehaviorTypes {

    public static final RegistryHelper<MapCodec<? extends DispenseBehavior>> HELPER = ForbiddenArcanus.REGISTRY_MANAGER.getHelper(Registries.DISPENSE_BEHAVIOR_TYPE);

    public static final Supplier<MapCodec<FullyGrowPlantDispenseBehavior>> FULLY_GROW_PLANT = HELPER.register("fully_grow_plant", () -> FullyGrowPlantDispenseBehavior.MAP_CODEC);
    public static final Supplier<MapCodec<SoulDispenseBehavior>> SOUL = HELPER.register("soul", () -> SoulDispenseBehavior.MAP_CODEC);

}
