package com.stal111.forbidden_arcanus.common.event;

import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MoltenMaterialType;
import com.stal111.forbidden_arcanus.common.block.entity.forge.ritual.Ritual;
import com.stal111.forbidden_arcanus.common.block.entity.magiccircle.MagicCircleType;
import com.stal111.forbidden_arcanus.common.item.enhancer.EnhancerDefinition;
import com.stal111.forbidden_arcanus.common.item.modifier.ItemModifier;
import com.stal111.forbidden_arcanus.common.item.wand.WandMaterial;
import com.stal111.forbidden_arcanus.common.research.Constellation;
import com.stal111.forbidden_arcanus.common.research.Knowledge;
import com.stal111.forbidden_arcanus.core.registry.FARegistries;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.registries.NewDatapackRegistryEvent;
import net.neoforged.neoforge.registries.NewRegistryEvent;

/**
 * @author stal111
 * @since 2023-02-19
 */
public class RegistryEvents {

    @SubscribeEvent
    public void newDatapackRegistry(NewDatapackRegistryEvent event) {
        event.worldRegistry(FARegistries.RITUAL, Ritual.DIRECT_CODEC, Ritual.DIRECT_CODEC);
        event.worldRegistry(FARegistries.ENHANCER_DEFINITION, EnhancerDefinition.DIRECT_CODEC, EnhancerDefinition.NETWORK_CODEC);
        event.worldRegistry(FARegistries.KNOWLEDGE, Knowledge.DIRECT_CODEC, Knowledge.DIRECT_CODEC);
        event.worldRegistry(FARegistries.CONSTELLATION, Constellation.CODEC, Constellation.CODEC);
        event.worldRegistry(FARegistries.MOLTEN_MATERIAL_TYPE, MoltenMaterialType.DIRECT_CODEC, MoltenMaterialType.DIRECT_CODEC);
        event.worldRegistry(FARegistries.MAGIC_CIRCLE, MagicCircleType.DIRECT_CODEC, MagicCircleType.DIRECT_CODEC);
        event.worldRegistry(FARegistries.ITEM_MODIFIER, ItemModifier.DIRECT_CODEC, ItemModifier.DIRECT_CODEC);
        event.worldRegistry(FARegistries.WAND_MATERIAL, WandMaterial.DIRECT_CODEC, WandMaterial.DIRECT_CODEC);
    }

    @SubscribeEvent
    public void newRegistry(NewRegistryEvent event) {
        event.register(FARegistries.RITUAL_RESULT_TYPE_REGISTRY);
        event.register(FARegistries.ENHANCER_EFFECT_REGISTRY);
        event.register(FARegistries.ENHANCER_EFFECT_CONDITION_REGISTRY);
        event.register(FARegistries.DARK_TRADER_VARIANT_REGISTRY);
        event.register(FARegistries.MUNDABITUR_INTERACTION_REGISTRY);
        event.register(FARegistries.PEDESTAL_EFFECT_REGISTRY);
        event.register(FARegistries.ESSENCE_SOURCE_REGISTRY);
    }
}
