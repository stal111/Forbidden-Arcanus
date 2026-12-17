package com.stal111.forbidden_arcanus.datagen

import com.stal111.forbidden_arcanus.common.block.dispenser.BuiltInDispenseBehaviors
import com.stal111.forbidden_arcanus.common.block.dispenser.FullyGrowPlantDispenseBehavior
import com.stal111.forbidden_arcanus.common.block.dispenser.SoulDispenseBehavior
import net.minecraft.core.dispenser.DispenseBehavior
import net.minecraft.core.dispenser.DropItemDispenseBehavior
import net.minecraft.data.worldgen.BootstrapContext
import net.valhelsia.dataforge.RegistryDataProvider

object ModDispenseBehaviors : RegistryDataProvider<List<DispenseBehavior>> {
    override fun bootstrap(context: BootstrapContext<List<DispenseBehavior>>) {
        context.register(
            BuiltInDispenseBehaviors.ARCANE_BONE_MEAL,
            listOf(
                FullyGrowPlantDispenseBehavior.INSTANCE
            )
        )

        context.register(
            BuiltInDispenseBehaviors.SOUL,
            listOf(
                SoulDispenseBehavior.INSTANCE,
                DropItemDispenseBehavior.INSTANCE
            )
        )
    }
}