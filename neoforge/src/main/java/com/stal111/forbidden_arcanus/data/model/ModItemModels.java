package com.stal111.forbidden_arcanus.data.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.core.init.ModItems;
import com.stal111.forbidden_arcanus.core.init.ModBlocks;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.models.ItemModelGenerators;
import net.minecraft.data.models.model.ModelLocationUtils;
import net.minecraft.data.models.model.ModelTemplate;
import net.minecraft.data.models.model.ModelTemplates;
import net.minecraft.data.models.model.TextureMapping;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.valhelsia.valhelsia_core.api.common.registry.helper.item.ItemRegistryEntry;
import net.valhelsia.valhelsia_core.datagen.model.ItemModelGenerator;

/**
 * @author stal111
 * @since 17.09.2023
 */
public class ModItemModels extends ItemModelGenerator {

    private static final String ARMOR = "armor";
    private static final String TOOL = "tool";

    public ModItemModels(ItemModelGenerators defaultGenerators) {
        super(defaultGenerators);
    }

    @Override
    public void generate() {
        PortedBlockModels.itemModels(this.output);
        this.generateFlatItem(ModItems.EDELWOOD_BUCKET);
        this.generateFlatItem(ModItems.EDELWOOD_WATER_BUCKET);
        this.generateFlatItem(ModItems.EDELWOOD_LAVA_BUCKET);
        this.generateFlatItem(ModItems.EDELWOOD_MILK_BUCKET);
        this.generateFlatItem(ModItems.EDELWOOD_POWDER_SNOW_BUCKET);
        this.generateFlatItem(ModItems.EDELWOOD_PUFFERFISH_BUCKET);
        this.generateFlatItem(ModItems.EDELWOOD_SALMON_BUCKET);
        this.generateFlatItem(ModItems.EDELWOOD_COD_BUCKET);
        this.generateFlatItem(ModItems.EDELWOOD_TROPICAL_FISH_BUCKET);
        this.generateFlatItem(ModItems.EDELWOOD_BAT_BUCKET);
        this.generateFlatItem(ModItems.EDELWOOD_SQUID_BUCKET);
        this.generateFlatItem(ModItems.EDELWOOD_GLOW_SQUID_BUCKET);
        this.generateFlatItem(ModItems.EDELWOOD_BEE_BUCKET);
        this.generateFlatItem(ModItems.EDELWOOD_MAGMA_CUBE_BUCKET);
        this.generateFlatItem(ModItems.EDELWOOD_STRIDER_BUCKET);
        this.generateFlatItem(ModItems.EDELWOOD_SLIME_BUCKET);
        this.generateFlatItem(ModItems.EDELWOOD_CHICKEN_BUCKET);
        this.generateFlatItem(ModItems.EDELWOOD_AXOLOTL_BUCKET);
        this.generateFlatItem(ModItems.EDELWOOD_ALLAY_BUCKET);
        this.generateFlatItem(ModItems.EDELWOOD_MUSHROOM_STEW_BUCKET);
        this.generateFlatItem(ModItems.EDELWOOD_BEETROOT_SOUP_BUCKET);
        this.generateFlatItem(ModItems.EDELWOOD_BAT_SOUP_BUCKET);
        this.generateFlatItem(ModItems.EDELWOOD_SUSPICIOUS_STEW_BUCKET);
        this.generateFlatItem(ModItems.OBSIDIANSTEEL_INGOT);
        this.generateFlatItem(ModItems.MUNDABITUR_DUST);
        this.generateFlatItem(ModItems.CORRUPTI_DUST);
        this.generateFlatItem(ModItems.FERROGNETIC_MIXTURE);
        this.generateFlatItem(ModItems.SOUL);
        this.generateFlatItem(ModItems.CORRUPT_SOUL);
        this.generateFlatItem(ModItems.ENCHANTED_SOUL);
        this.generateFlatItem(ModItems.AUREAL_BOTTLE);
        this.generateFlatItem(ModItems.SPLASH_AUREAL_BOTTLE);
        this.generateFlatItem(ModItems.ARCANE_CRYSTAL);
        this.generateFlatItem(ModItems.CORRUPTED_ARCANE_CRYSTAL);
        this.generateFlatItem(ModItems.RUNE);
        this.generateFlatItem(ModItems.STELLARITE_PIECE);
        this.generateFlatItem(ModItems.CONDENSED_EXPERIENCE);
        this.generateFlatItem(ModItems.ARCANE_CRYSTAL_DUST_SPECK);
        this.generateFlatItem(ModItems.ECTOPLASM_BOTTLE);
        this.generateFlatItem(ModItems.CONTAINMENT_CAPSULE);
        this.generateFlatItem(ModItems.ENCAPSULATED_BLACK_HOLE);
        ModelTemplates.FLAT_ITEM.create(ModelLocationUtils.getModelLocation(ModBlocks.NIPA.get().asItem()), TextureMapping.layer0(ForbiddenArcanus.location("item/nipa")), this.output);
        ModelTemplates.FLAT_ITEM.create(ModelLocationUtils.getModelLocation(ModBlocks.BLACK_HOLE.get().asItem()), TextureMapping.layer0(ForbiddenArcanus.location("item/dark_matter")), this.output, (modelLocation, map) -> {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("parent", "minecraft:builtin/entity");
            JsonObject display = new JsonObject();
            display.add("gui", transform(30, 225, 0, 0, 0, 0, 0.625F));
            display.add("ground", transform(0, 0, 0, 0, 3, 0, 0.25F));
            display.add("fixed", transform(0, 0, 0, 0, 0, 0, 0.5F));
            display.add("thirdperson_righthand", transform(75, 45, 0, 0, 2.5F, 0, 0.375F));
            display.add("firstperson_righthand", transform(0, 45, 0, 0, 0, 0, 0.4F));
            display.add("firstperson_lefthand", transform(0, 225, 0, 0, 0, 0, 0.4F));
            jsonObject.add("display", display);
            return jsonObject;
        });
        this.generateFlatItem(ModItems.DARK_NETHER_STAR);
        this.generateFlatItem(ModItems.DEORUM_NUGGET);
        this.generateFlatItem(ModItems.DEORUM_INGOT);
        this.generateFlatItem(ModItems.ARCANE_CRYSTAL_DUST);
        this.generateFlatItem(ModItems.ARCANE_BONE_MEAL);
        this.generateFlatItem(ModItems.DARK_MATTER);
        this.generateFlatItem(ModItems.ENDER_PEARL_FRAGMENT);
        this.generateFlatItem(ModItems.DRAGON_SCALE);
        this.generateFlatItem(ModItems.SILVER_DRAGON_SCALE);
        this.generateFlatItem(ModItems.GOLDEN_DRAGON_SCALE);
        this.generateFlatItem(ModItems.AQUATIC_DRAGON_SCALE);
        this.generateFlatItem(ModItems.BAT_WING);
        this.generateFlatItem(ModItems.BAT_SOUP);
        this.generateFlatItem(ModItems.TENTACLE);
        this.generateFlatItem(ModItems.COOKED_TENTACLE);
        this.generateFlatItem(ModItems.EDELWOOD_STICK, ModelTemplates.FLAT_HANDHELD_ITEM);
        this.generateFlatItem(ModItems.WAX);
        this.generateFlatItem(ModItems.SPAWNER_SCRAP);
        this.generateFlatItem(ModItems.BOOM_ARROW);
        this.generateFlatItem(ModItems.DRACO_ARCANUS_ARROW);
        this.generateFlatItem(ModItems.EDELWOOD_OIL);
        this.generateFlatItem(ModItems.AURUM_BOAT);
        this.generateFlatItem(ModItems.AURUM_CHEST_BOAT);
        this.generateFlatItem(ModItems.EDELWOOD_BOAT);
        this.generateFlatItem(ModItems.EDELWOOD_CHEST_BOAT);
        this.generateFlatItem(ModItems.APPLY_MODIFIER_SMITHING_TEMPLATE);
        this.generateFlatItem(TOOL, ModItems.DRACO_ARCANUS_STAFF, ModelTemplates.FLAT_HANDHELD_ITEM);
        this.generateFlatItem(TOOL, ModItems.DRACO_ARCANUS_SWORD, ModelTemplates.FLAT_HANDHELD_ITEM);
        this.generateFlatItem(TOOL, ModItems.DRACO_ARCANUS_SHOVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
        this.generateFlatItem(TOOL, ModItems.DRACO_ARCANUS_PICKAXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        this.generateFlatItem(TOOL, ModItems.DRACO_ARCANUS_AXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        this.generateFlatItem(TOOL, ModItems.DRACO_ARCANUS_HOE, ModelTemplates.FLAT_HANDHELD_ITEM);
        this.generateFlatItem(TOOL, ModItems.DRACO_ARCANUS_SCEPTER, ModelTemplates.FLAT_HANDHELD_ITEM);
        this.generateFlatItem(TOOL, ModItems.DEORUM_SWORD, ModelTemplates.FLAT_HANDHELD_ITEM);
        this.generateFlatItem(TOOL, ModItems.DEORUM_SHOVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
        this.generateFlatItem(TOOL, ModItems.DEORUM_PICKAXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        this.generateFlatItem(TOOL, ModItems.DEORUM_AXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        this.generateFlatItem(TOOL, ModItems.DEORUM_HOE, ModelTemplates.FLAT_HANDHELD_ITEM);
        this.generateFlatItem(ModItems.OMEGA_ARCOIN);
        this.generateFlatItem(ARMOR, ModItems.DRACO_ARCANUS_HELMET, ModelTemplates.FLAT_ITEM);
        this.generateFlatItem(ARMOR, ModItems.DRACO_ARCANUS_CHESTPLATE, ModelTemplates.FLAT_ITEM);
        this.generateFlatItem(ARMOR, ModItems.DRACO_ARCANUS_LEGGINGS, ModelTemplates.FLAT_ITEM);
        this.generateFlatItem(ARMOR, ModItems.DRACO_ARCANUS_BOOTS, ModelTemplates.FLAT_ITEM);
        this.generateFlatItem(ARMOR, ModItems.TYR_HELMET, ModelTemplates.FLAT_ITEM);
        this.generateFlatItem(ARMOR, ModItems.TYR_CHESTPLATE, ModelTemplates.FLAT_ITEM);
        this.generateFlatItem(ARMOR, ModItems.TYR_LEGGINGS, ModelTemplates.FLAT_ITEM);
        this.generateFlatItem(ARMOR, ModItems.TYR_BOOTS, ModelTemplates.FLAT_ITEM);
        ModelTemplates.TWO_LAYERED_ITEM.create(ModelLocationUtils.getModelLocation(ModItems.MORTEM_HELMET.get()), TextureMapping.layered(ForbiddenArcanus.location("item/armor/mortem_helmet"), ForbiddenArcanus.location("item/armor/mortem_helmet_overlay")), this.output);
        ModelTemplates.TWO_LAYERED_ITEM.create(ModelLocationUtils.getModelLocation(ModItems.MORTEM_CHESTPLATE.get()), TextureMapping.layered(ForbiddenArcanus.location("item/armor/mortem_chestplate"), ForbiddenArcanus.location("item/armor/mortem_chestplate_overlay")), this.output);
        ModelTemplates.TWO_LAYERED_ITEM.create(ModelLocationUtils.getModelLocation(ModItems.MORTEM_LEGGINGS.get()), TextureMapping.layered(ForbiddenArcanus.location("item/armor/mortem_leggings"), ForbiddenArcanus.location("item/armor/mortem_leggings_overlay")), this.output);
        ModelTemplates.TWO_LAYERED_ITEM.create(ModelLocationUtils.getModelLocation(ModItems.MORTEM_BOOTS.get()), TextureMapping.layered(ForbiddenArcanus.location("item/armor/mortem_boots"), ForbiddenArcanus.location("item/armor/mortem_boots_overlay")), this.output);
        this.generateFlatItem(ModItems.PURIFYING_SOAP);
        this.generateFlatItem(ModItems.WET_PURIFYING_SOAP);
        this.generateFlatItem(TOOL, ModItems.SLIMEC_PICKAXE, ModelTemplates.FLAT_HANDHELD_ITEM);
        this.generateFlatItem(ModItems.CHERRY);
        this.generateFlatItem(ModItems.CLOTH);
        this.generateFlatItem(ModItems.ROTTEN_LEATHER);

        this.generateFlatItem("enhancer", ModItems.ARTISAN_RELIC, ModelTemplates.FLAT_ITEM);
        this.generateFlatItem("enhancer", ModItems.CRESCENT_MOON, ModelTemplates.FLAT_ITEM);
        this.generateFlatItem("enhancer", ModItems.CRIMSON_STONE, ModelTemplates.FLAT_ITEM);
        this.generateFlatItem("enhancer", ModItems.SOUL_CRIMSON_STONE, ModelTemplates.FLAT_ITEM);
        this.generateFlatItem("enhancer", ModItems.ELEMENTARIUM, ModelTemplates.FLAT_ITEM);
        this.generateFlatItem("enhancer", ModItems.DIVINE_PACT, ModelTemplates.FLAT_ITEM);
        this.generateFlatItem("enhancer", ModItems.MALEDICTUS_PACT, ModelTemplates.FLAT_ITEM);
        this.generateFlatItem(ModItems.BLACKSMITH_GAVEL_HEAD);
        this.generateFlatItem("tool", ModItems.WOODEN_BLACKSMITH_GAVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
        this.generateFlatItem("tool", ModItems.STONE_BLACKSMITH_GAVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
        this.generateFlatItem("tool", ModItems.GOLDEN_BLACKSMITH_GAVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
        this.generateFlatItem("tool", ModItems.IRON_BLACKSMITH_GAVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
        this.generateFlatItem("tool", ModItems.DIAMOND_BLACKSMITH_GAVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
        this.generateFlatItem("tool", ModItems.NETHERITE_BLACKSMITH_GAVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
        this.generateFlatItem("tool", ModItems.DEORUM_BLACKSMITH_GAVEL, ModelTemplates.FLAT_HANDHELD_ITEM);
        this.generateFlatItem(ModItems.ETERNAL_STELLA);
        this.generateFlatItem(ModItems.TERRASTOMP_PRISM);
        this.generateFlatItem(ModItems.SEA_PRISM);
        this.generateFlatItem(ModItems.WHIRLWIND_PRISM);
        this.generateFlatItem(ModItems.SMELTER_PRISM);
        this.generateFlatItem(ModItems.SOUL_BINDING_CRYSTAL);
        this.generateFlatItem(ModItems.AUREAL_WARDSTONE);
        this.generateWandItem(ModItems.MAGIC_WAND, "wooden_magic_wand", "arcane_crystal");
        ModItems.WANDS.forEach(wand -> ModelTemplates.FLAT_HANDHELD_ROD_ITEM.create(ModelLocationUtils.getModelLocation(wand.get()), TextureMapping.layer0(ForbiddenArcanus.location("item/wand/" + wand.getKey().location().getPath())), this.output));

        ModModelTemplates.QUANTUM_CATCHER.create(ModelLocationUtils.getModelLocation(ModItems.QUANTUM_CATCHER.get()), ModTextureMapping.quantumCatcher(""), this.output);
        ModItems.DYED_QUANTUM_CATCHERS.forEach((color, registryEntry) -> {
            ModModelTemplates.QUANTUM_CATCHER.create(ModelLocationUtils.getModelLocation(registryEntry.get()), ModTextureMapping.quantumCatcher("/" + color), this.output);
        });
        ModModelTemplates.QUANTUM_CATCHER.create(ModelLocationUtils.getModelLocation(ModItems.BOSS_CATCHER.get()), ModTextureMapping.quantumCatcher("/boss_catcher"), this.output);

        var aurealTank0 = this.generateFlatItem("aureal_tank", ModItems.AUREAL_TANK, "_0", ModelTemplates.FLAT_ITEM);
        var aurealTank1 = this.generateFlatItem("aureal_tank", ModItems.AUREAL_TANK, "_1", ModelTemplates.FLAT_ITEM);
        var aurealTank2 = this.generateFlatItem("aureal_tank", ModItems.AUREAL_TANK, "_2", ModelTemplates.FLAT_ITEM);
        var aurealTank3 = this.generateFlatItem("aureal_tank", ModItems.AUREAL_TANK, "_3", ModelTemplates.FLAT_ITEM);

        var aurealTankMax = this.generateFlatItem("aureal_tank", ModItems.AUREAL_TANK, "_max", ModelTemplates.FLAT_ITEM);
        var aurealTankMax0 = this.generateFlatItem("aureal_tank", ModItems.AUREAL_TANK, "_max_0", ModelTemplates.FLAT_ITEM);
        var aurealTankMax1 = this.generateFlatItem("aureal_tank", ModItems.AUREAL_TANK, "_max_1", ModelTemplates.FLAT_ITEM);
        var aurealTankMax2 = this.generateFlatItem("aureal_tank", ModItems.AUREAL_TANK, "_max_2", ModelTemplates.FLAT_ITEM);
        var aurealTankMax3 = this.generateFlatItem("aureal_tank", ModItems.AUREAL_TANK, "_max_3", ModelTemplates.FLAT_ITEM);

        this.generateWithOverrides("aureal_tank", ModItems.AUREAL_TANK,
                new ModelPredicate(aurealTank0, ModelProperty.of("amount", 0.25F), ModelProperty.of("max", 0.0F)),
                new ModelPredicate(aurealTank1, ModelProperty.of("amount", 0.5F), ModelProperty.of("max", 0.0F)),
                new ModelPredicate(aurealTank2, ModelProperty.of("amount", 0.75F), ModelProperty.of("max", 0.0F)),
                new ModelPredicate(aurealTank3, ModelProperty.of("amount", 1.0F), ModelProperty.of("max", 0.0F)),
                new ModelPredicate(aurealTankMax, ModelProperty.of("amount", 0.0F), ModelProperty.of("max", 1.0F)),
                new ModelPredicate(aurealTankMax0, ModelProperty.of("amount", 0.25F), ModelProperty.of("max", 1.0F)),
                new ModelPredicate(aurealTankMax1, ModelProperty.of("amount", 0.5F), ModelProperty.of("max", 1.0F)),
                new ModelPredicate(aurealTankMax2, ModelProperty.of("amount", 0.75F), ModelProperty.of("max", 1.0F)),
                new ModelPredicate(aurealTankMax3, ModelProperty.of("amount", 1.0F), ModelProperty.of("max", 1.0F))
        );

        this.generateFlatItem(ModItems.TEST_TUBE);

        var bloodTestTube0 = this.generateFlatItem("blood_test_tube", ModItems.BLOOD_TEST_TUBE, "_0", ModelTemplates.FLAT_ITEM);
        var bloodTestTube1 = this.generateFlatItem("blood_test_tube", ModItems.BLOOD_TEST_TUBE, "_1", ModelTemplates.FLAT_ITEM);
        var bloodTestTube2 = this.generateFlatItem("blood_test_tube", ModItems.BLOOD_TEST_TUBE, "_2", ModelTemplates.FLAT_ITEM);
        var bloodTestTube3 = this.generateFlatItem("blood_test_tube", ModItems.BLOOD_TEST_TUBE, "_3", ModelTemplates.FLAT_ITEM);
        var bloodTestTube4 = this.generateFlatItem("blood_test_tube", ModItems.BLOOD_TEST_TUBE, "_4", ModelTemplates.FLAT_ITEM);
        var bloodTestTube5 = this.generateFlatItem("blood_test_tube", ModItems.BLOOD_TEST_TUBE, "_5", ModelTemplates.FLAT_ITEM);

        this.generateWithOverrides("blood_test_tube", ModItems.BLOOD_TEST_TUBE,
                new ModelPredicate(bloodTestTube0, ModelProperty.of("amount", 0.1F)),
                new ModelPredicate(bloodTestTube1, ModelProperty.of("amount", 0.25F)),
                new ModelPredicate(bloodTestTube2, ModelProperty.of("amount", 0.5F)),
                new ModelPredicate(bloodTestTube3, ModelProperty.of("amount", 0.75F)),
                new ModelPredicate(bloodTestTube4, ModelProperty.of("amount", 0.9F)),
                new ModelPredicate(bloodTestTube5, ModelProperty.of("amount", 1.0F))
        );
    }

    private ResourceLocation generateFlatItem(ItemRegistryEntry<? extends Item> item) {
        return this.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
    }

    private ResourceLocation generateFlatItem(String folder, ItemRegistryEntry<? extends Item> item, ModelTemplate template) {
        return template.create(ModelLocationUtils.getModelLocation(item.get()), TextureMapping.layer0(getItemTexture(item.get(), folder, "")), this.output);
    }

    private ResourceLocation generateFlatItem(ItemRegistryEntry<? extends Item> item, ModelTemplate template) {
        return template.create(ModelLocationUtils.getModelLocation(item.get()), TextureMapping.layer0(item.get()), this.output);
    }

    private ResourceLocation generateFlatItem(String folder, ItemRegistryEntry<? extends Item> item, String modelSuffix, ModelTemplate template) {
        return template.create(ModLocationUtils.getItem(folder, item, modelSuffix), TextureMapping.layer0(getItemTexture(item.get(), folder, modelSuffix)), this.output);
    }

    private ResourceLocation generateFlatItem(ItemRegistryEntry<Item> item, String modelSuffix, ModelTemplate template) {
        return template.create(ModelLocationUtils.getModelLocation(item.get(), modelSuffix), TextureMapping.layer0(TextureMapping.getItemTexture(item.get(), modelSuffix)), this.output);
    }

    private ResourceLocation generateWandItem(ItemRegistryEntry<? extends Item> item, String wand, String pommel) {
        return ModModelTemplates.FLAT_HANDHELD_WAND.create(ModelLocationUtils.getModelLocation(item.get()), TextureMapping.layered(ForbiddenArcanus.location("item/wand/" + wand), ForbiddenArcanus.location("item/wand/pommel/" + pommel)), this.output);
    }

    public static ResourceLocation getItemTexture(Item item, String folder, String suffix) {
        ResourceLocation resourcelocation = BuiltInRegistries.ITEM.getKey(item);
        return resourcelocation.withPath(path -> {
            return "item/" + folder + "/" + path + suffix;
        });
    }

    private void generateWithOverrides(String folder, Holder<Item> item, ModelPredicate... predicates) {
        ModelTemplates.FLAT_ITEM.create(ModLocationUtils.getItem(item), TextureMapping.layer0(getItemTexture(item.value(), folder, "")), this.output, (modelLocation, map) -> {
            JsonObject jsonObject = ModelTemplates.TWO_LAYERED_ITEM.createBaseTemplate(modelLocation, map);
            JsonArray jsonArray = new JsonArray();

            for (ModelPredicate predicate : predicates) {
                predicate.serialize(jsonArray);
            }

            jsonObject.add("overrides", jsonArray);

            return jsonObject;
        });
    }

    public record ModelPredicate(ResourceLocation modelLocation, ModelProperty... properties) {

        public void serialize(JsonArray jsonArray) {
            JsonObject entry = new JsonObject();
            JsonObject predicate = new JsonObject();

            for (ModelProperty property : properties) {
                property.serialize(predicate);
            }

            entry.add("predicate", predicate);
            entry.addProperty("model", this.modelLocation.toString());

            jsonArray.add(entry);
        }
    }

    public record ModelProperty(ResourceLocation name, float value) {

        public static ModelProperty of(String name, float value) {
            return new ModelProperty(ForbiddenArcanus.location(name), value);
        }

        public void serialize(JsonObject jsonObject) {
            jsonObject.addProperty(this.name.toString(), this.value);
        }
    }

    private static JsonObject transform(float rx, float ry, float rz, float tx, float ty, float tz, float scale) {
        JsonObject object = new JsonObject();
        JsonArray rotation = new JsonArray();
        rotation.add(rx);
        rotation.add(ry);
        rotation.add(rz);
        JsonArray translation = new JsonArray();
        translation.add(tx);
        translation.add(ty);
        translation.add(tz);
        JsonArray scaleArray = new JsonArray();
        scaleArray.add(scale);
        scaleArray.add(scale);
        scaleArray.add(scale);
        object.add("rotation", rotation);
        object.add("translation", translation);
        object.add("scale", scaleArray);
        return object;
    }
}
