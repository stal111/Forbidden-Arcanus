package com.stal111.forbidden_arcanus.common.item;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.core.init.ModItems;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.valhelsia.valhelsia_core.api.common.registry.helper.MappedRegistryHelper;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Supplier;

/**
 * @author stal111
 * @since 25.04.2024
 */
public class FAArmorMaterials {

    public static final MappedRegistryHelper<ArmorMaterial> HELPER = ForbiddenArcanus.REGISTRY_MANAGER.getHelper(Registries.ARMOR_MATERIAL);

    public static final Holder<ArmorMaterial> DRACO_ARCANUS = register("draco_arcanus", Util.make(new EnumMap<>(ArmorItem.Type.class), map ->  {
        map.put(ArmorItem.Type.BOOTS, 6);
        map.put(ArmorItem.Type.LEGGINGS, 8);
        map.put(ArmorItem.Type.CHESTPLATE, 10);
        map.put(ArmorItem.Type.HELMET, 6);
    }), 15, SoundEvents.ARMOR_EQUIP_GENERIC, () -> Ingredient.of(ModItems.DRAGON_SCALE.get()), 2.0F, 0.0F);

    public static final Holder<ArmorMaterial> TYR = register("tyr", Util.make(new EnumMap<>(ArmorItem.Type.class), map ->  {
        map.put(ArmorItem.Type.BOOTS, 7);
        map.put(ArmorItem.Type.LEGGINGS, 10);
        map.put(ArmorItem.Type.CHESTPLATE, 12);
        map.put(ArmorItem.Type.HELMET, 8);
    }), 15, SoundEvents.ARMOR_EQUIP_GENERIC, () -> Ingredient.of(ModItems.GOLDEN_DRAGON_SCALE.get(), ModItems.AQUATIC_DRAGON_SCALE.get()), 3.0F, 0.1F);

    public static final Holder<ArmorMaterial> MORTEM = HELPER.register("mortem", () -> new ArmorMaterial(Util.make(new EnumMap<>(ArmorItem.Type.class), map ->  {
        map.put(ArmorItem.Type.BOOTS, 1);
        map.put(ArmorItem.Type.LEGGINGS, 4);
        map.put(ArmorItem.Type.CHESTPLATE, 5);
        map.put(ArmorItem.Type.HELMET, 1);
    }), 6, SoundEvents.ARMOR_EQUIP_GENERIC, () -> Ingredient.of(ModItems.CLOTH.get()), List.of(new ArmorMaterial.Layer(ForbiddenArcanus.location("mortem"), "", true), new ArmorMaterial.Layer(ForbiddenArcanus.location("mortem"), "_overlay", false)), 1.0F, 0.0F));

    public static Holder<ArmorMaterial> register(String name, EnumMap<ArmorItem.Type, Integer> protectionFunctionForType, int enchantmentValue, Holder<SoundEvent> sound, Supplier<Ingredient> repairIngredient, float toughness, float knockbackResistance) {
        return HELPER.register(name, () -> new ArmorMaterial(protectionFunctionForType, enchantmentValue, sound, repairIngredient, List.of(new ArmorMaterial.Layer(ForbiddenArcanus.location(name))), toughness, knockbackResistance));
    }
}
