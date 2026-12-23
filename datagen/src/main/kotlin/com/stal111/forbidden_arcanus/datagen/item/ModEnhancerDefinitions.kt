package com.stal111.forbidden_arcanus.datagen.item

import com.stal111.forbidden_arcanus.common.essence.EssenceType
import com.stal111.forbidden_arcanus.common.item.enhancer.BuiltInEnhancers
import com.stal111.forbidden_arcanus.common.item.enhancer.EnhancerDefinition
import com.stal111.forbidden_arcanus.common.item.enhancer.EnhancerTarget
import com.stal111.forbidden_arcanus.common.item.enhancer.effect.ConditionalEffect
import com.stal111.forbidden_arcanus.common.item.enhancer.effect.ModifyRequiredEssenceEffect
import com.stal111.forbidden_arcanus.common.item.enhancer.effect.MultiplySoulDurationEffect
import com.stal111.forbidden_arcanus.common.item.enhancer.effect.ReplaceEnhancerEffect
import com.stal111.forbidden_arcanus.core.init.ModItems
import net.minecraft.core.Holder
import net.minecraft.core.registries.Registries
import net.minecraft.data.worldgen.BootstrapContext
import net.minecraft.network.chat.Component
import net.minecraft.world.attribute.EnvironmentAttributes
import net.minecraft.world.clock.WorldClocks
import net.minecraft.world.level.MoonPhase
import net.minecraft.world.level.storage.loot.IntRangePredicate
import net.minecraft.world.level.storage.loot.predicates.AllOfCondition
import net.minecraft.world.level.storage.loot.predicates.AnyOfCondition
import net.minecraft.world.level.storage.loot.predicates.EnvironmentAttributeCheck
import net.minecraft.world.level.storage.loot.predicates.TimeCheck
import net.valhelsia.dataforge.RegistryDataProvider
import java.util.*
import java.util.function.Function
import java.util.stream.Collectors

object ModEnhancerDefinitions : RegistryDataProvider<EnhancerDefinition> {
    override fun bootstrap(context: BootstrapContext<EnhancerDefinition>) {
        val overworldClock = context.lookup(Registries.WORLD_CLOCK).getOrThrow(WorldClocks.OVERWORLD)
        val isNight = TimeCheck.time(overworldClock, IntRangePredicate.range(13000, 22999)).setPeriod(24000L)
        val isCrescentMoon = AnyOfCondition.anyOf(
            EnvironmentAttributeCheck.environmentAttribute(EnvironmentAttributes.MOON_PHASE, MoonPhase.WAXING_CRESCENT),
            EnvironmentAttributeCheck.environmentAttribute(EnvironmentAttributes.MOON_PHASE, MoonPhase.WANING_CRESCENT)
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
                ConditionalEffect(
                    ModifyRequiredEssenceEffect.multiply(EssenceType.AUREAL, 0.95F),
                    Holder.direct(isNight.invert().build())
                ),
                ConditionalEffect(
                    ModifyRequiredEssenceEffect.multiply(EssenceType.AUREAL, 0.9F),
                    Holder.direct(AllOfCondition.allOf(isNight, isCrescentMoon.invert()).build())
                ),
                ConditionalEffect(
                    ModifyRequiredEssenceEffect.multiply(EssenceType.AUREAL, 0.8F),
                    Holder.direct(AllOfCondition.allOf(isNight, isCrescentMoon).build())
                )
            )
        )
        context.register(
            BuiltInEnhancers.CRIMSON_STONE,
            EnhancerDefinition.create(
                generateDescription("crimson_stone", EnhancerTarget.HEPHAESTUS_FORGE, EnhancerTarget.CLIBANO),
                ModItems.CRIMSON_STONE.get(),
                ModifyRequiredEssenceEffect.multiply(EssenceType.ECTOPLASM, 0.5F),
                MultiplySoulDurationEffect(1.3)
            )
        )
        context.register(
            BuiltInEnhancers.SOUL_CRIMSON_STONE,
            EnhancerDefinition.create(
                generateDescription("soul_crimson_stone", EnhancerTarget.HEPHAESTUS_FORGE),
                ModItems.SOUL_CRIMSON_STONE.get(),
                ModifyRequiredEssenceEffect.set(EssenceType.AUREAL, 0),
                ModifyRequiredEssenceEffect.set(EssenceType.ECTOPLASM, 0),
                ModifyRequiredEssenceEffect.set(EssenceType.BLOOD, 0),
                ModifyRequiredEssenceEffect.set(EssenceType.EXPERIENCE, 0),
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
