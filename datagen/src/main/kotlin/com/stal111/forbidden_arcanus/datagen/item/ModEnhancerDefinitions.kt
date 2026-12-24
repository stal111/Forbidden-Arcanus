package com.stal111.forbidden_arcanus.datagen.item

import com.stal111.forbidden_arcanus.common.essence.EssenceType
import com.stal111.forbidden_arcanus.common.item.enhancer.BuiltInEnhancers
import com.stal111.forbidden_arcanus.common.item.enhancer.EnhancerDefinition
import com.stal111.forbidden_arcanus.common.item.enhancer.EnhancerTarget
import com.stal111.forbidden_arcanus.common.item.enhancer.effect.ModifyEctoplasmDurationEffect
import com.stal111.forbidden_arcanus.common.item.enhancer.effect.ModifyRequiredEssenceEffect
import com.stal111.forbidden_arcanus.common.item.enhancer.effect.ReplaceEnhancerEffect
import com.stal111.forbidden_arcanus.core.init.ModItems
import com.stal111.forbidden_arcanus.util.IntModifier
import net.minecraft.core.Holder
import net.minecraft.data.worldgen.BootstrapContext
import net.minecraft.network.chat.Component
import net.minecraft.util.Mth
import net.minecraft.world.attribute.EnvironmentAttributes
import net.minecraft.world.level.MoonPhase
import net.minecraft.world.level.storage.loot.predicates.AnyOfCondition
import net.minecraft.world.level.storage.loot.predicates.EnvironmentAttributeCheck
import net.minecraft.world.level.storage.loot.providers.number.floats.ConditionalValue
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProvider
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders
import net.valhelsia.dataforge.RegistryDataProvider
import java.util.*
import java.util.function.Function
import java.util.stream.Collectors

object ModEnhancerDefinitions : RegistryDataProvider<EnhancerDefinition> {
    override fun bootstrap(context: BootstrapContext<EnhancerDefinition>) {
        val moonHeight = ContextFloatProviders.cos(
            ContextFloatProviders.mul(
                ContextFloatProviders.forEnvironmentAttribute(EnvironmentAttributes.MOON_ANGLE),
                ContextFloatProviders.exactly(Mth.DEG_TO_RAD)
            )
        )
        val isCrescentMoon = AnyOfCondition.anyOf(
            EnvironmentAttributeCheck.environmentAttribute(EnvironmentAttributes.MOON_PHASE, MoonPhase.WAXING_CRESCENT),
            EnvironmentAttributeCheck.environmentAttribute(EnvironmentAttributes.MOON_PHASE, MoonPhase.WANING_CRESCENT)
        )
        val normalMoonCurve = ContextFloatProviders.sub(
            ContextFloatProviders.exactly(0.9F),
            ContextFloatProviders.mul(ContextFloatProviders.exactly(0.05F), moonHeight)
        )
        val crescentMoonCurve = ContextFloatProviders.sub(
            ContextFloatProviders.exactly(0.875F),
            ContextFloatProviders.mul(ContextFloatProviders.exactly(0.075F), moonHeight)
        )
        val crescentMoonMultiplier = Holder.direct<ContextFloatProvider>(
            ConditionalValue(Holder.direct(isCrescentMoon.build()), crescentMoonCurve, normalMoonCurve)
        )

        context.register(
            BuiltInEnhancers.ARTISAN_RELIC,
            EnhancerDefinition.create(
                generateDescription("artisan_relic", EnhancerTarget.HEPHAESTUS_FORGE, EnhancerTarget.CLIBANO),
                ModItems.ARTISAN_RELIC.get(),
                ModifyRequiredEssenceEffect.multiply(EssenceType.EXPERIENCE, 0.75F)
            )
        )
        context.register(
            BuiltInEnhancers.CRESCENT_MOON,
            EnhancerDefinition.create(
                generateDescription("crescent_moon", EnhancerTarget.HEPHAESTUS_FORGE),
                ModItems.CRESCENT_MOON.get(),
                ModifyRequiredEssenceEffect.multiply(EssenceType.AUREAL, crescentMoonMultiplier)
            )
        )
        context.register(
            BuiltInEnhancers.CRIMSON_STONE,
            EnhancerDefinition.create(
                generateDescription("crimson_stone", EnhancerTarget.HEPHAESTUS_FORGE, EnhancerTarget.CLIBANO),
                ModItems.CRIMSON_STONE.get(),
                ModifyRequiredEssenceEffect.multiply(EssenceType.ECTOPLASM, 0.5F),
                ModifyEctoplasmDurationEffect(IntModifier.multiply(1.3F))
            )
        )
        context.register(
            BuiltInEnhancers.SOUL_CRIMSON_STONE,
            EnhancerDefinition.create(
                generateDescription("soul_crimson_stone", EnhancerTarget.HEPHAESTUS_FORGE),
                ModItems.SOUL_CRIMSON_STONE.get(),
                ModifyRequiredEssenceEffect.setAll(0),
                ReplaceEnhancerEffect.replaceWith(ModItems.CRIMSON_STONE.get())
            )
        )
        context.register(
            BuiltInEnhancers.ELEMENTARIUM,
            EnhancerDefinition.create(
                generateDescription("elementarium", EnhancerTarget.HEPHAESTUS_FORGE),
                ModItems.ELEMENTARIUM.get()
            )
        )
        context.register(
            BuiltInEnhancers.DIVINE_PACT,
            EnhancerDefinition.create(
                generateDescription("divine_pact", EnhancerTarget.HEPHAESTUS_FORGE),
                ModItems.DIVINE_PACT.get()
            )
        )
        context.register(
            BuiltInEnhancers.MALEDICTUS_PACT,
            EnhancerDefinition.create(
                generateDescription("maledictus_pact", EnhancerTarget.HEPHAESTUS_FORGE),
                ModItems.MALEDICTUS_PACT.get()
            )
        )
    }

    private fun generateDescription(
        key: String,
        vararg targets: EnhancerTarget
    ): MutableMap<EnhancerTarget, Component> {
        return Arrays.stream(targets).collect(
            Collectors.toMap(Function.identity()) { Component.translatable("item.forbidden_arcanus.enhancer." + key + "." + it.serializedName) }
        )
    }
}
