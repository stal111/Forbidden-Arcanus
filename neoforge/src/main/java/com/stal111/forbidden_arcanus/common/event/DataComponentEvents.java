package com.stal111.forbidden_arcanus.common.event;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssenceType;
import com.stal111.forbidden_arcanus.common.entity.attribute.FAAttributes;
import com.stal111.forbidden_arcanus.common.essence.EssenceValue;
import com.stal111.forbidden_arcanus.core.init.ModDataComponents;
import com.stal111.forbidden_arcanus.core.init.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.resources.ResourceKey;
import com.stal111.forbidden_arcanus.core.registry.FARegistries;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

/**
 * @author stal111
 * @since 07.05.2024
 */
@EventBusSubscriber
public class DataComponentEvents {

    public static final ResourceLocation ARMOR_HELMET = ForbiddenArcanus.location("armor.helmet");
    public static final ResourceLocation ARMOR_CHESTPLATE = ForbiddenArcanus.location("armor.chestplate");
    public static final ResourceLocation ARMOR_LEGGINGS = ForbiddenArcanus.location("armor.leggings");
    public static final ResourceLocation ARMOR_BOOTS = ForbiddenArcanus.location("armor.boots");

    @SubscribeEvent
    public static void modifyComponents(ModifyDefaultComponentsEvent event) {
        event.modify(Items.EXPERIENCE_BOTTLE, builder -> builder.set(ModDataComponents.ESSENCE_VALUE.get(), EssenceValue.of(EssenceType.EXPERIENCE, 15)));
        wandMaterial(event, ModItems.ARCANE_CRYSTAL.get(), "arcane_crystal");
        wandMaterial(event, ModItems.CORRUPTED_ARCANE_CRYSTAL.get(), "corrupted_arcane_crystal");
        wandMaterial(event, ModItems.RUNE.get(), "rune");
        wandMaterial(event, ModItems.DEORUM_INGOT.get(), "deorum");
        wandMaterial(event, ModItems.STYGIAN_STEEL_INGOT.get(), "stygian_steel");
        wandMaterial(event, ModItems.STELLARITE_PIECE.get(), "stellarite");
        wandMaterial(event, Items.AMETHYST_SHARD, "amethyst");
        wandMaterial(event, Items.DIAMOND, "diamond");
        wandMaterial(event, Items.ECHO_SHARD, "echo_shard");
        wandMaterial(event, Items.EMERALD, "emerald");
        wandMaterial(event, Items.ENDER_PEARL, "ender_pearl");
        wandMaterial(event, Items.LAPIS_LAZULI, "lapis_lazuli");
        wandMaterial(event, Items.NETHER_STAR, "nether_star");
        wandMaterial(event, Items.PRISMARINE_SHARD, "prismarine");
        wandMaterial(event, Items.QUARTZ, "quartz");
        wandMaterial(event, Items.COPPER_INGOT, "copper");
        wandMaterial(event, Items.GOLD_INGOT, "gold");
        wandMaterial(event, Items.IRON_INGOT, "iron");
        wandMaterial(event, Items.NETHERITE_INGOT, "netherite");
    }

    private static void wandMaterial(ModifyDefaultComponentsEvent event, Item item, String material) {
        event.modify(item, builder -> builder.set(ModDataComponents.PROVIDES_WAND_MATERIAL.get(), ResourceKey.create(FARegistries.WAND_MATERIAL, ForbiddenArcanus.location(material))));
    }

    @SubscribeEvent
    public static void modifyAttributes(ItemAttributeModifierEvent event) {
        if (event.getItemStack().is(ModItems.DRACO_ARCANUS_HELMET)) {
            event.addModifier(FAAttributes.AUREAL_REGENERATION, new AttributeModifier(ARMOR_HELMET, 1, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.HEAD);
        } else if (event.getItemStack().is(ModItems.DRACO_ARCANUS_CHESTPLATE)) {
            event.addModifier(FAAttributes.AUREAL_REGENERATION, new AttributeModifier(ARMOR_CHESTPLATE, 2, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.CHEST);
        } else if (event.getItemStack().is(ModItems.DRACO_ARCANUS_LEGGINGS)) {
            event.addModifier(FAAttributes.AUREAL_REGENERATION, new AttributeModifier(ARMOR_LEGGINGS, 1, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.LEGS);
        } else if (event.getItemStack().is(ModItems.DRACO_ARCANUS_BOOTS)) {
            event.addModifier(FAAttributes.AUREAL_REGENERATION, new AttributeModifier(ARMOR_BOOTS, 1, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.FEET);
        } else if (event.getItemStack().is(ModItems.TYR_HELMET)) {
            event.addModifier(FAAttributes.AUREAL_REGENERATION, new AttributeModifier(ARMOR_HELMET, 2, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.HEAD);
        } else if (event.getItemStack().is(ModItems.TYR_CHESTPLATE)) {
            event.addModifier(FAAttributes.AUREAL_REGENERATION, new AttributeModifier(ARMOR_CHESTPLATE, 4, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.CHEST);
        } else if (event.getItemStack().is(ModItems.TYR_LEGGINGS)) {
            event.addModifier(FAAttributes.AUREAL_REGENERATION, new AttributeModifier(ARMOR_LEGGINGS, 2, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.LEGS);
        } else if (event.getItemStack().is(ModItems.TYR_BOOTS)) {
            event.addModifier(FAAttributes.AUREAL_REGENERATION, new AttributeModifier(ARMOR_BOOTS, 2, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.FEET);
        }
    }
}
