package com.stal111.forbidden_arcanus.common.block.dispenser;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.valhelsia.valhelsia_core.api.common.util.ResourceKeyHelper;

import java.util.List;

public final class BuiltInDispenseBehaviors {

    public static final ResourceKeyHelper<List<DispenseBehavior>> HELPER = ForbiddenArcanus.REGISTRY_MANAGER.createKeyHelper(Registries.DISPENSE_BEHAVIOR);

    public static final ResourceKey<List<DispenseBehavior>> ARCANE_BONE_MEAL = HELPER.createKey("arcane_bone_meal");
    public static final ResourceKey<List<DispenseBehavior>> SOUL = HELPER.createKey("soul");

}
