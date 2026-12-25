package com.stal111.forbidden_arcanus.common.item;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SmithingTemplateItem;

import java.util.List;

/**
 * @author stal111
 * @since 2023-08-10
 */
public class SmithingTemplateConstants {

    private static final ChatFormatting DESCRIPTION_FORMAT = ChatFormatting.BLUE;
    private static final Component ITEM_MODIFIER_APPLIES_TO = Component.translatable(Util.makeDescriptionId("item", ForbiddenArcanus.identifier("smithing_template.item_modifier.applies_to"))).withStyle(DESCRIPTION_FORMAT);
    private static final Component ITEM_MODIFIER_INGREDIENTS = Component.translatable(Util.makeDescriptionId("item", ForbiddenArcanus.identifier("smithing_template.item_modifier.ingredients"))).withStyle(DESCRIPTION_FORMAT);
    private static final Component ITEM_MODIFIER_ADDITIONS_SLOT_DESCRIPTION = Component.translatable(Util.makeDescriptionId("item", ForbiddenArcanus.identifier("smithing_template.item_modifier.additions_slot_description")));
    private static final Component ITEM_MODIFIER_BASE_SLOT_DESCRIPTION = Component.translatable(Util.makeDescriptionId("item", ForbiddenArcanus.identifier("smithing_template.item_modifier.base_slot_description")));

    private static final Identifier EMPTY_SLOT_HELMET = Identifier.withDefaultNamespace("item/empty_armor_slot_helmet");
    private static final Identifier EMPTY_SLOT_CHESTPLATE = Identifier.withDefaultNamespace("item/empty_armor_slot_chestplate");
    private static final Identifier EMPTY_SLOT_LEGGINGS = Identifier.withDefaultNamespace("item/empty_armor_slot_leggings");
    private static final Identifier EMPTY_SLOT_BOOTS = Identifier.withDefaultNamespace("item/empty_armor_slot_boots");
    private static final Identifier EMPTY_SLOT_HOE = Identifier.withDefaultNamespace("item/empty_slot_hoe");
    private static final Identifier EMPTY_SLOT_AXE = Identifier.withDefaultNamespace("item/empty_slot_axe");
    private static final Identifier EMPTY_SLOT_SWORD = Identifier.withDefaultNamespace("item/empty_slot_sword");
    private static final Identifier EMPTY_SLOT_SHOVEL = Identifier.withDefaultNamespace("item/empty_slot_shovel");
    private static final Identifier EMPTY_SLOT_PICKAXE = Identifier.withDefaultNamespace("item/empty_slot_pickaxe");
    private static final Identifier EMPTY_SLOT_INGOT = Identifier.withDefaultNamespace("item/empty_slot_ingot");

    public static SmithingTemplateItem createItemModifierTemplate(Item.Properties properties) {
        return new SmithingTemplateItem(ITEM_MODIFIER_APPLIES_TO, ITEM_MODIFIER_INGREDIENTS, ITEM_MODIFIER_BASE_SLOT_DESCRIPTION, ITEM_MODIFIER_ADDITIONS_SLOT_DESCRIPTION, createItemModifierIconList(), createItemModifierMaterialList(), properties);
    }

    private static List<Identifier> createItemModifierIconList() {
        return List.of(EMPTY_SLOT_HELMET, EMPTY_SLOT_SWORD, EMPTY_SLOT_CHESTPLATE, EMPTY_SLOT_PICKAXE, EMPTY_SLOT_LEGGINGS, EMPTY_SLOT_AXE, EMPTY_SLOT_BOOTS, EMPTY_SLOT_HOE, EMPTY_SLOT_SHOVEL);
    }

    private static List<Identifier> createItemModifierMaterialList() {
        return List.of(EMPTY_SLOT_INGOT);
    }
}
