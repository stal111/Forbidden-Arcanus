package com.stal111.forbidden_arcanus.data.model;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import net.minecraft.resources.ResourceLocation;

import java.util.function.BiConsumer;
import java.util.function.Supplier;

public final class PortedBlockModels {

    private PortedBlockModels() {
    }

    public static void itemModels(BiConsumer<ResourceLocation, Supplier<JsonElement>> output) {
        model(output, "asterite_block", "{\"parent\":\"forbidden_arcanus:block/asterite_block\"}");
        model(output, "asterite_debris", "{\"parent\":\"forbidden_arcanus:block/asterite_debris\"}");
        model(output, "stygian_steel_block", "{\"parent\":\"forbidden_arcanus:block/stygian_steel_block\"}");
        model(output, "gilded_darkstone", "{\"parent\":\"forbidden_arcanus:block/gilded_darkstone\"}");
        model(output, "arcane_chiseled_darkstone", "{\"parent\":\"forbidden_arcanus:block/arcane_chiseled_darkstone\"}");
        model(output, "runic_chiseled_polished_darkstone", "{\"parent\":\"forbidden_arcanus:block/runic_chiseled_polished_darkstone\"}");
        model(output, "arcane_polished_darkstone_rod", "{\"parent\":\"forbidden_arcanus:block/arcane_polished_darkstone_rod\"}");
        model(output, "deorum_pressure_plate", "{\"parent\":\"forbidden_arcanus:block/deorum_pressure_plate\"}");
        model(output, "arcane_dark_stone", "{\"parent\":\"forbidden_arcanus:block/arcane_dark_stone\"}");
        model(output, "candle_lamp", "{\"parent\":\"forbidden_arcanus:block/candle_lamp\"}");
        model(output, "stone_candelabra", "{\"parent\":\"item/generated\",\"textures\":{\"layer0\":\"forbidden_arcanus:item/stone_candelabra\"}}");
        model(output, "iron_candelabra", "{\"parent\":\"item/generated\",\"textures\":{\"layer0\":\"forbidden_arcanus:item/iron_candelabra\"}}");
        model(output, "deorum_candelabra", "{\"parent\":\"item/generated\",\"textures\":{\"layer0\":\"forbidden_arcanus:item/deorum_candelabra\"}}");
    }

    private static void model(BiConsumer<ResourceLocation, Supplier<JsonElement>> output, String name, String json) {
        output.accept(ForbiddenArcanus.location("item/" + name), () -> JsonParser.parseString(json));
    }
}
