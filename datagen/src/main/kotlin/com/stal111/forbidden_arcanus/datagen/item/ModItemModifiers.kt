package com.stal111.forbidden_arcanus.datagen.item

import com.stal111.forbidden_arcanus.ForbiddenArcanus
import com.stal111.forbidden_arcanus.common.item.modifier.BuiltInItemModifiers
import com.stal111.forbidden_arcanus.common.item.modifier.ItemModifier
import com.stal111.forbidden_arcanus.common.item.modifier.ItemModifier.DisplaySettings
import com.stal111.forbidden_arcanus.common.item.modifier.effect.AutoSmeltEffect
import com.stal111.forbidden_arcanus.common.item.modifier.effect.FluidMiningSpeedEffect
import com.stal111.forbidden_arcanus.common.item.modifier.effect.ItemMagnetEffect
import com.stal111.forbidden_arcanus.common.item.modifier.effect.KeepOnDeathEffect
import com.stal111.forbidden_arcanus.common.item.modifier.effect.ModifierEffect
import com.stal111.forbidden_arcanus.common.item.modifier.effect.PeriodicHealEffect
import com.stal111.forbidden_arcanus.common.item.modifier.effect.UnbreakableEffect
import com.stal111.forbidden_arcanus.util.ModTags
import net.minecraft.advancements.predicates.DataComponentMatchers
import net.minecraft.advancements.predicates.ItemPredicate
import net.minecraft.core.component.DataComponentType
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.Registries
import net.minecraft.data.worldgen.BootstrapContext
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.tags.ItemTags
import net.minecraft.tags.TagKey
import net.minecraft.util.Util
import net.minecraft.world.entity.EquipmentSlotGroup
import net.minecraft.world.item.Item
import net.minecraft.world.item.enchantment.Enchantment
import net.neoforged.neoforge.common.Tags
import net.valhelsia.dataforge.RegistryDataProvider

object ModItemModifiers : RegistryDataProvider<ItemModifier> {

    override fun bootstrap(context: BootstrapContext<ItemModifier>) {
        val itemsGetter = context.lookup(Registries.ITEM)

        val eternalPredicate = ItemPredicate.Builder.item().withComponents(
            DataComponentMatchers.Builder.components()
                .any<DataComponentType<*>>(DataComponents.MAX_DAMAGE)
                .any<DataComponentType<*>>(DataComponents.DAMAGE).build()
        ).build()
        val harvestingToolPredicate = ItemPredicate.Builder.item().of(itemsGetter, ModTags.Items.HARVESTING_TOOLS).build()
        val isToolPredicate = ItemPredicate.Builder.item().withComponents(
            DataComponentMatchers.Builder.components()
                .any<DataComponentType<*>>(DataComponents.TOOL)
                .build()
        ).build()
        val magnetizedPredicate = ItemPredicate.Builder.item().of(itemsGetter, ItemTags.FOOT_ARMOR).build()
        val aquaticPredicate = ItemPredicate.Builder.item().of(itemsGetter, ItemTags.HEAD_ARMOR).build()
        val soulBoundPredicate =
            ItemPredicate.Builder.item().of(itemsGetter, ModTags.Items.SOULBOUND_APPLICABLE).build()

        context.registerModifier(
            BuiltInItemModifiers.ETERNAL,
            eternalPredicate,
            ModTags.Items.ETERNAL_INCOMPATIBLE,
            ModTags.Enchantments.ETERNAL_INCOMPATIBLE,
            ForbiddenArcanus.identifier("eternal/eternal"),
            UnbreakableEffect.INSTANCE,
        )
        context.registerModifier(
            BuiltInItemModifiers.FIERY,
            harvestingToolPredicate,
            ModTags.Items.FIERY_INCOMPATIBLE,
            ModTags.Enchantments.FIERY_INCOMPATIBLE,
            ForbiddenArcanus.identifier("fiery/fiery"),
            AutoSmeltEffect.INSTANCE,
        )
        context.registerModifier(
            BuiltInItemModifiers.MAGNETIZED,
            magnetizedPredicate,
            ModTags.Items.MAGNETIZED_INCOMPATIBLE,
            ModTags.Enchantments.MAGNETIZED_INCOMPATIBLE,
            ForbiddenArcanus.identifier("magnetized/magnetized"),
            ItemMagnetEffect.of(EquipmentSlotGroup.FEET, 2.5, 1.5),
        )
        context.registerModifier(
            BuiltInItemModifiers.DEMOLISHING,
            isToolPredicate,
            ModTags.Items.DEMOLISHING_INCOMPATIBLE,
            ModTags.Enchantments.DEMOLISHING_INCOMPATIBLE,
            ForbiddenArcanus.identifier("demolishing/demolishing"),
        )
        context.registerModifier(
            BuiltInItemModifiers.AQUATIC,
            aquaticPredicate,
            ModTags.Items.AQUATIC_INCOMPATIBLE,
            ModTags.Enchantments.AQUATIC_INCOMPATIBLE,
            ForbiddenArcanus.identifier("aquatic/aquatic"),
            PeriodicHealEffect.inFluid(EquipmentSlotGroup.HEAD, 2.0F, 100, Tags.Fluids.WATER),
            FluidMiningSpeedEffect.fullSpeedIn(EquipmentSlotGroup.HEAD, Tags.Fluids.WATER),
        )
        context.registerModifier(
            BuiltInItemModifiers.SOULBOUND,
            soulBoundPredicate,
            ModTags.Items.SOULBOUND_INCOMPATIBLE,
            ModTags.Enchantments.SOULBOUND_INCOMPATIBLE,
            ForbiddenArcanus.identifier("soulbound/soulbound"),
            KeepOnDeathEffect.INSTANCE,
        )
    }

    private fun BootstrapContext<ItemModifier>.registerModifier(
        key: ResourceKey<ItemModifier>,
        predicate: ItemPredicate,
        incompatibleItems: TagKey<Item>,
        incompatibleEnchantments: TagKey<Enchantment>,
        texture: Identifier,
        vararg effects: ModifierEffect,
    ) {
        this.register(
            key,
            ItemModifier(
                predicate,
                this.lookup(Registries.ITEM).getOrThrow(incompatibleItems),
                this.lookup(Registries.ENCHANTMENT).getOrThrow(incompatibleEnchantments),
                effects.toList(),
                DisplaySettings(
                    Component.translatable(Util.makeDescriptionId("modifier", key.identifier())),
                    texture,
                )
            )
        )
    }
}
