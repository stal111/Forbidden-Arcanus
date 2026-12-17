package com.stal111.forbidden_arcanus.core.init;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.Map;

public final class PortAliases {

    public static final Map<String, String> MERGED = Map.ofEntries(
            Map.entry("cherry_peach", "cherry"),
            Map.entry("xpetrified_orb", "condensed_experience"),
            Map.entry("soul_extractor", "ecto_blaster"),
            Map.entry("obsidiansteel_ingot", "stygian_steel_ingot"),
            Map.entry("obsidiansteel_block", "stygian_steel_block"),
            Map.entry("reinforced_arcane_golden_blacksmith_gavel", "deorum_blacksmith_gavel"),
            Map.entry("reinforced_arcane_golden_hoe", "deorum_hoe"),
            Map.entry("reinforced_arcane_golden_axe", "deorum_axe"),
            Map.entry("reinforced_arcane_golden_pickaxe", "deorum_pickaxe"),
            Map.entry("reinforced_arcane_golden_shovel", "deorum_shovel"),
            Map.entry("reinforced_arcane_golden_sword", "deorum_sword"),
            Map.entry("reinforced_deorum_sword", "deorum_sword"),
            Map.entry("reinforced_deorum_shovel", "deorum_shovel"),
            Map.entry("reinforced_deorum_pickaxe", "deorum_pickaxe"),
            Map.entry("reinforced_deorum_axe", "deorum_axe"),
            Map.entry("reinforced_deorum_hoe", "deorum_hoe"),
            Map.entry("reinforced_deorum_blacksmith_gavel", "deorum_blacksmith_gavel"),
            Map.entry("obsidian_ingot", "stygian_steel_ingot"),
            Map.entry("processed_obsidian_block", "stygian_steel_block"),
            Map.entry("arcane_gold_ingot", "deorum_ingot"),
            Map.entry("arcane_gold_nugget", "deorum_nugget"),
            Map.entry("arcane_golden_blacksmith_gavel", "deorum_blacksmith_gavel"),
            Map.entry("arcane_golden_sword", "deorum_sword"),
            Map.entry("arcane_golden_shovel", "deorum_shovel"),
            Map.entry("arcane_golden_pickaxe", "deorum_pickaxe"),
            Map.entry("arcane_golden_axe", "deorum_axe"),
            Map.entry("arcane_golden_hoe", "deorum_hoe"),
            Map.entry("arcane_golden_candelabra", "deorum_candelabra"),
            Map.entry("wall_arcane_golden_candelabra", "wall_deorum_candelabra"),
            Map.entry("hanging_arcane_golden_candelabra", "hanging_deorum_candelabra"),
            Map.entry("arcane_gold_block", "deorum_block"),
            Map.entry("arcane_golden_glass", "deorum_glass"),
            Map.entry("arcane_golden_glass_pane", "deorum_glass_pane"),
            Map.entry("arcane_golden_lantern", "deorum_lantern"),
            Map.entry("arcane_golden_soul_lantern", "deorum_soul_lantern"),
            Map.entry("arcane_gold_door", "deorum_door"),
            Map.entry("arcane_gold_trapdoor", "deorum_trapdoor"),
            Map.entry("arcane_golden_chain", "deorum_chain"),
            Map.entry("arcane_gold_pressure_plate", "deorum_pressure_plate")
    );

    public static final Map<String, String> REPLACED_BY = Map.ofEntries(
            Map.entry("forbidden_arcanus:arcane_gilded_darkstone", "forbidden_arcanus:gilded_darkstone"),
            Map.entry("forbidden_arcanus:arcane_chiseled_polished_darkstone", "forbidden_arcanus:gilded_chiseled_polished_darkstone"),
            Map.entry("forbidden_arcanus:arcane_darkstone_pedestal", "forbidden_arcanus:darkstone_pedestal"),
            Map.entry("forbidden_arcanus:golden_orchid", "forbidden_arcanus:yellow_orchid"),
            Map.entry("forbidden_arcanus:golden_feather", "minecraft:feather"),
            Map.entry("forbidden_arcanus:golden_orchid_seeds", "forbidden_arcanus:yellow_orchid"),
            Map.entry("forbidden_arcanus:arcane_glass_pane", "forbidden_arcanus:deorum_glass_pane"),
            Map.entry("forbidden_arcanus:arcane_glass", "forbidden_arcanus:deorum_glass"),
            Map.entry("forbidden_arcanus:darkstone_upgrade_smithing_template", "forbidden_arcanus:apply_modifier_smithing_template"),
            Map.entry("forbidden_arcanus:runestone", "forbidden_arcanus:runic_stone"),
            Map.entry("forbidden_arcanus:iron_chain", "minecraft:chain"),
            Map.entry("forbidden_arcanus:candle", "minecraft:candle")
    );

    public static final Map<String, String> ITEMS_ONLY = Map.of(
            "hephaestus_forge_tier_1", "hephaestus_forge",
            "hephaestus_forge_tier_2", "hephaestus_forge",
            "hephaestus_forge_tier_3", "hephaestus_forge",
            "hephaestus_forge_tier_4", "hephaestus_forge",
            "hephaestus_forge_tier_5", "hephaestus_forge"
    );

    private PortAliases() {
    }

    public static void onRegister(RegisterEvent event) {
        if (event.getRegistryKey().equals(Registries.ITEM) || event.getRegistryKey().equals(Registries.BLOCK)) {
            MERGED.forEach((from, to) -> event.getRegistry().addAlias(ForbiddenArcanus.location(from), ForbiddenArcanus.location(to)));
            REPLACED_BY.forEach((from, to) -> event.getRegistry().addAlias(net.minecraft.resources.ResourceLocation.parse(from), net.minecraft.resources.ResourceLocation.parse(to)));
        }
        if (event.getRegistryKey().equals(Registries.ITEM)) {
            ITEMS_ONLY.forEach((from, to) -> event.getRegistry().addAlias(ForbiddenArcanus.location(from), ForbiddenArcanus.location(to)));
        }
    }
}
