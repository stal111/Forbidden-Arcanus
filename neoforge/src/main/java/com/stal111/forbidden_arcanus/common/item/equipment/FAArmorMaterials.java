package com.stal111.forbidden_arcanus.common.item.equipment;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.common.entity.attribute.FAAttributes;
import com.stal111.forbidden_arcanus.util.ModTags;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;

import java.util.EnumMap;
import java.util.Map;

/**
 * @author stal111
 * @since 25.04.2024
 */
public class FAArmorMaterials {

    public static final ArmorMaterial DRACO_ARCANUS = new ArmorMaterial(40, makeDefense(6, 8, 10, 6), 15, SoundEvents.ARMOR_EQUIP_GENERIC, 2.0F, 0.0F, ModTags.Items.REPAIRS_DRACO_ARCANUS_ARMOR, FAEquipmentAssets.DRACO_ARCANUS);
    public static final ArmorMaterial TYR = new ArmorMaterial(42, makeDefense(7, 10, 12, 8), 15, SoundEvents.ARMOR_EQUIP_GENERIC, 3.0F, 0.1F, ModTags.Items.REPAIRS_TYR_ARMOR, FAEquipmentAssets.TYR);

    public static ItemAttributeModifiers createAttributes(ArmorMaterial material, ArmorType type, double aurealRegeneration) {
        ItemAttributeModifiers modifiers = material.createAttributes(type);

        if (aurealRegeneration > 0.0) {
            modifiers = modifiers.withModifierAdded(
                    FAAttributes.AUREAL_REGENERATION,
                    new AttributeModifier(ForbiddenArcanus.identifier("armor." + type.getName()), aurealRegeneration, AttributeModifier.Operation.ADD_VALUE),
                    EquipmentSlotGroup.bySlot(type.getSlot())
            );
        }

        return modifiers;
    }

    private static Map<ArmorType, Integer> makeDefense(int boots, int legs, int chest, int helm) {
        return new EnumMap<>(
                Map.of(ArmorType.BOOTS, boots, ArmorType.LEGGINGS, legs, ArmorType.CHESTPLATE, chest, ArmorType.HELMET, helm)
        );
    }
}
