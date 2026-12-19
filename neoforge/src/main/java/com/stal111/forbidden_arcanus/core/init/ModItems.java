package com.stal111.forbidden_arcanus.core.init;

import java.util.List;

import com.stal111.forbidden_arcanus.common.item.EctoplasmExtractorItem;
import com.stal111.forbidden_arcanus.common.item.EncapsulatedBlackHoleItem;
import com.stal111.forbidden_arcanus.common.essence.EssenceStorage;

import net.minecraft.world.item.component.Unbreakable;
import com.stal111.forbidden_arcanus.common.item.CandelabraItem;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.Rarity;
import com.stal111.forbidden_arcanus.common.item.ForbiddenmiconItem;
import com.stal111.forbidden_arcanus.common.item.ObsidianSkullShieldItem;
import com.stal111.forbidden_arcanus.common.item.WetPurifyingSoapItem;
import com.stal111.forbidden_arcanus.common.item.PurifyingSoapItem;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.EntityType;
import com.stal111.forbidden_arcanus.common.item.ModFoods;
import com.stal111.forbidden_arcanus.common.item.bucket.EdelwoodSuspiciousStewBucketItem;
import com.stal111.forbidden_arcanus.common.item.bucket.EdelwoodSoupBucketItem;
import com.stal111.forbidden_arcanus.common.item.bucket.EdelwoodMobBucketItem;
import net.minecraft.world.food.FoodProperties;
import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssenceType;
import com.stal111.forbidden_arcanus.common.entity.ModBoat;
import com.stal111.forbidden_arcanus.common.essence.EssenceValue;
import com.stal111.forbidden_arcanus.common.item.*;
import com.stal111.forbidden_arcanus.common.item.bucket.BucketFamily;
import com.stal111.forbidden_arcanus.common.item.bucket.CapacityBucketItem;
import com.stal111.forbidden_arcanus.common.item.bucket.CapacityMilkBucketItem;
import com.stal111.forbidden_arcanus.common.item.bucket.SolidCapacityBucketItem;
import com.stal111.forbidden_arcanus.common.item.component.AurealCost;
import com.stal111.forbidden_arcanus.common.item.component.RitualStarter;
import com.stal111.forbidden_arcanus.common.item.component.ToggleableState;
import com.stal111.forbidden_arcanus.common.item.component.WandParts;
import com.stal111.forbidden_arcanus.common.item.mundabitur.MundabiturDustItem;
import com.stal111.forbidden_arcanus.common.item.wand.WandPart;
import com.stal111.forbidden_arcanus.common.item.wand.WandStats;
import com.stal111.forbidden_arcanus.data.enhancer.ModEnhancerDefinitions;
import com.stal111.forbidden_arcanus.util.ModTags;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Unit;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.valhelsia.valhelsia_core.api.common.registry.RegistryClass;
import net.valhelsia.valhelsia_core.api.common.registry.helper.item.ItemEntrySet;
import net.valhelsia.valhelsia_core.api.common.registry.helper.item.ItemRegistryEntry;
import net.valhelsia.valhelsia_core.api.common.registry.helper.item.ItemRegistryHelper;

/**
 * Mod Items <br>
 * Forbidden Arcanus - com.stal111.forbidden_arcanus.init.ModItems
 *
 * @author Valhelsia Team
 * @version 1.19 - 2.1.0
 * @since 2021-01-26
 */
public class ModItems implements RegistryClass {

    public static final ItemRegistryHelper HELPER = ForbiddenArcanus.REGISTRY_MANAGER.getItemHelper();

    public static final ItemRegistryEntry<Item> ARCANE_CRYSTAL = HELPER.register("arcane_crystal", () -> new Item(new Item.Properties()));
    public static final ItemRegistryEntry<Item> CORRUPTED_ARCANE_CRYSTAL = HELPER.register("corrupted_arcane_crystal", () -> new Item(new Item.Properties()));
    public static final ItemRegistryEntry<Item> ARCANE_CRYSTAL_DUST = HELPER.register("arcane_crystal_dust", () -> new Item(new Item.Properties()));
    public static final ItemRegistryEntry<Item> ARCANE_CRYSTAL_DUST_SPECK = HELPER.register("arcane_crystal_dust_speck", () -> new Item(new Item.Properties()));
    public static final ItemRegistryEntry<Item> DEORUM_INGOT = HELPER.register("deorum_ingot", () -> new Item(new Item.Properties()));
    public static final ItemRegistryEntry<Item> DEORUM_NUGGET = HELPER.register("deorum_nugget", () -> new Item(new Item.Properties()));
    public static final ItemRegistryEntry<Item> CONDENSED_EXPERIENCE = HELPER.register("condensed_experience", () -> new XpetrifiedOrbItem(new Item.Properties().stacksTo(16).component(ModDataComponents.ESSENCE_VALUE, EssenceValue.of(EssenceType.EXPERIENCE, 91))));
    public static final ItemRegistryEntry<Item> ETERNAL_STELLA = HELPER.register("eternal_stella", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final ItemRegistryEntry<Item> MUNDABITUR_DUST = HELPER.register("mundabitur_dust", () -> new MundabiturDustItem(new Item.Properties()));
    public static final ItemRegistryEntry<Item> CORRUPTI_DUST = HELPER.register("corrupti_dust", () -> new Item(new Item.Properties()));
    public static final ItemRegistryEntry<Item> DARK_MATTER = HELPER.register("dark_matter", () -> new DarkMatterItem(new Item.Properties()));
    public static final ItemRegistryEntry<Item> OBSIDIANSTEEL_INGOT = HELPER.register("obsidiansteel_ingot", () -> new Item(new Item.Properties()));
    public static final ItemRegistryEntry<Item> SOUL = HELPER.register("soul", () -> new Item(new Item.Properties().component(ModDataComponents.ESSENCE_VALUE, EssenceValue.of(EssenceType.ECTOPLASM, 1))));
    public static final ItemRegistryEntry<DarkSoulItem> CORRUPT_SOUL = HELPER.register("corrupt_soul", () -> new DarkSoulItem(new Item.Properties().component(ModDataComponents.ESSENCE_VALUE, EssenceValue.of(EssenceType.ECTOPLASM, 1))));
    public static final ItemRegistryEntry<Item> ENCHANTED_SOUL = HELPER.register("enchanted_soul", () -> new Item(new Item.Properties().component(ModDataComponents.ESSENCE_VALUE, EssenceValue.of(EssenceType.ECTOPLASM, 10))));
    public static final ItemRegistryEntry<Item> RUNE = HELPER.register("rune", () -> new Item(new Item.Properties()));
    public static final ItemRegistryEntry<Item> ENDER_PEARL_FRAGMENT = HELPER.register("ender_pearl_fragment", () -> new Item(new Item.Properties()));
    public static final ItemRegistryEntry<Item> DRAGON_SCALE = HELPER.register("dragon_scale", () -> new Item(new Item.Properties()));
    public static final ItemRegistryEntry<Item> SILVER_DRAGON_SCALE = HELPER.register("silver_dragon_scale", () -> new Item(new Item.Properties()));
    public static final ItemRegistryEntry<Item> GOLDEN_DRAGON_SCALE = HELPER.register("golden_dragon_scale", () -> new Item(new Item.Properties()));
    public static final ItemRegistryEntry<Item> AQUATIC_DRAGON_SCALE = HELPER.register("aquatic_dragon_scale", () -> new Item(new Item.Properties()));
    public static final ItemRegistryEntry<Item> SPECTRAL_EYE_AMULET = HELPER.register("spectral_eye_amulet", () -> new SpectralEyeAmuletItem(new Item.Properties().rarity(Rarity.RARE).stacksTo(1).component(ModDataComponents.TOGGLEABLE_STATE, ToggleableState.DEFAULT)));
    public static final ItemRegistryEntry<Item> BAT_WING = HELPER.register("bat_wing", () -> new Item(new Item.Properties().food(ModFoods.BAT_WING)));
    public static final ItemRegistryEntry<Item> BAT_SOUP = HELPER.register("bat_soup", () -> new Item(new Item.Properties().stacksTo(1).food(ModFoods.BAT_SOUP)));
    public static final ItemRegistryEntry<Item> TENTACLE = HELPER.register("tentacle", () -> new Item(new Item.Properties().food(ModFoods.TENTACLE)));
    public static final ItemRegistryEntry<Item> COOKED_TENTACLE = HELPER.register("cooked_tentacle", () -> new Item(new Item.Properties().food(ModFoods.COOKED_TENTACLE)));
    public static final ItemRegistryEntry<Item> EDELWOOD_STICK = HELPER.register("edelwood_stick", () -> new Item(new Item.Properties()));
    public static final ItemRegistryEntry<Item> WAX = HELPER.register("wax", () -> new Item(new Item.Properties()));
    public static final ItemRegistryEntry<FerrogneticMixtureItem> FERROGNETIC_MIXTURE = HELPER.register("ferrognetic_mixture", () -> new FerrogneticMixtureItem(new Item.Properties()));
    public static final ItemRegistryEntry<Item> SOUL_BINDING_CRYSTAL = HELPER.register("soul_binding_crystal", () -> new Item(new Item.Properties()));
    public static final ItemRegistryEntry<Item> AUREAL_WARDSTONE = HELPER.register("aureal_wardstone", () -> new Item(new Item.Properties().requiredFeatures(ForbiddenArcanus.PREVIEW)));
    public static final ItemRegistryEntry<Item> SPAWNER_SCRAP = HELPER.register("spawner_scrap", () -> new Item(new Item.Properties()));
    public static final ItemRegistryEntry<Item> QUANTUM_CATCHER = HELPER.register("quantum_catcher", () -> new QuantumCatcherItem(ModTags.EntityTypes.QUANTUM_CATCHER_BLACKLISTED, new Item.Properties().component(ModDataComponents.SHOWS_AUREAL_METER.get(), Unit.INSTANCE)));
    public static final ItemEntrySet<QuantumCatcherItem, DyeColor> DYED_QUANTUM_CATCHERS = HELPER.registerColorEntrySet("quantum_catcher", dyeColor -> new QuantumCatcherItem(ModTags.EntityTypes.QUANTUM_CATCHER_BLACKLISTED, new Item.Properties().component(ModDataComponents.SHOWS_AUREAL_METER.get(), Unit.INSTANCE)));
    public static final ItemRegistryEntry<Item> BOSS_CATCHER = HELPER.register("boss_catcher", () -> new QuantumCatcherItem(ModTags.EntityTypes.BOSS_CATCHER_BLACKLISTED, new Item.Properties().component(ModDataComponents.SHOWS_AUREAL_METER.get(), Unit.INSTANCE)));
    public static final ItemRegistryEntry<Item> ARTISAN_RELIC = HELPER.register("artisan_relic", () -> new Item(new Item.Properties().component(ModDataComponents.ENHANCER.value(), ModEnhancerDefinitions.ARTISAN_RELIC)));
    public static final ItemRegistryEntry<Item> CRESCENT_MOON = HELPER.register("crescent_moon", () -> new Item(new Item.Properties().component(ModDataComponents.ENHANCER.value(), ModEnhancerDefinitions.CRESCENT_MOON)));
    public static final ItemRegistryEntry<Item> CRIMSON_STONE = HELPER.register("crimson_stone", () -> new Item(new Item.Properties().component(ModDataComponents.ENHANCER.value(), ModEnhancerDefinitions.CRIMSON_STONE)));
    public static final ItemRegistryEntry<Item> SOUL_CRIMSON_STONE = HELPER.register("soul_crimson_stone", () -> new Item(new Item.Properties().component(ModDataComponents.ENHANCER.value(), ModEnhancerDefinitions.SOUL_CRIMSON_STONE)));
    public static final ItemRegistryEntry<Item> ELEMENTARIUM = HELPER.register("elementarium", () -> new Item(new Item.Properties().component(ModDataComponents.ENHANCER.value(), ModEnhancerDefinitions.ELEMENTARIUM)));
    public static final ItemRegistryEntry<Item> DIVINE_PACT = HELPER.register("divine_pact", () -> new Item(new Item.Properties().component(ModDataComponents.ENHANCER.value(), ModEnhancerDefinitions.DIVINE_PACT)));
    public static final ItemRegistryEntry<Item> MALEDICTUS_PACT = HELPER.register("maledictus_pact", () -> new Item(new Item.Properties().component(ModDataComponents.ENHANCER.value(), ModEnhancerDefinitions.MALEDICTUS_PACT)));

    public static final ItemRegistryEntry<Item> AUREAL_TANK = HELPER.register("aureal_tank", () -> new AurealTankItem(new Item.Properties().stacksTo(1).component(ModDataComponents.ESSENCE_STORAGE, AurealTankItem.DEFAULT_DATA)));

    public static final ItemRegistryEntry<BlockItem> UTREM_JAR = HELPER.register("utrem_jar", () -> new BlockItem(ModBlocks.UTREM_JAR.get(), new Item.Properties()));
    public static final ItemRegistryEntry<BlockItem> ESSENCE_UTREM_JAR = HELPER.register("essence_utrem_jar", () -> new BlockItem(ModBlocks.ESSENCE_UTREM_JAR.get(), new Item.Properties().component(ModDataComponents.EMPTY_ITEM, ModItems.UTREM_JAR)));

    public static final ItemRegistryEntry<AurealBottleItem> AUREAL_BOTTLE = HELPER.register("aureal_bottle", () -> new AurealBottleItem(new Item.Properties().stacksTo(16).component(ModDataComponents.ESSENCE_VALUE, EssenceValue.of(EssenceType.AUREAL, 35)).component(ModDataComponents.SHOWS_AUREAL_METER.get(), Unit.INSTANCE)));
    public static final ItemRegistryEntry<SplashAurealBottleItem> SPLASH_AUREAL_BOTTLE = HELPER.register("splash_aureal_bottle", () -> new SplashAurealBottleItem(new Item.Properties().stacksTo(16).component(ModDataComponents.ESSENCE_VALUE, EssenceValue.of(EssenceType.AUREAL, 30)).component(ModDataComponents.SHOWS_AUREAL_METER.get(), Unit.INSTANCE)));
    public static final ItemRegistryEntry<Item> ECTOPLASM_BOTTLE = HELPER.register("ectoplasm_bottle", () -> new Item(new Item.Properties().stacksTo(16).component(ModDataComponents.ESSENCE_VALUE, EssenceValue.of(EssenceType.ECTOPLASM, 21))));
    public static final ItemRegistryEntry<Item> CONTAINMENT_CAPSULE = HELPER.register("containment_capsule", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final ItemRegistryEntry<Item> ENCAPSULATED_BLACK_HOLE = HELPER.register("encapsulated_black_hole", () -> new EncapsulatedBlackHoleItem(ModBlocks.BLACK_HOLE.get(), new Item.Properties().stacksTo(1)));
    public static final ItemRegistryEntry<ArcaneBoneMealItem> ARCANE_BONE_MEAL = HELPER.register("arcane_bone_meal", () -> new ArcaneBoneMealItem(new Item.Properties()));
    public static final ItemRegistryEntry<Item> TEST_TUBE = HELPER.register("test_tube", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final ItemRegistryEntry<BloodTestTubeItem> BLOOD_TEST_TUBE = HELPER.register("blood_test_tube", () -> new BloodTestTubeItem(new Item.Properties().stacksTo(1).component(ModDataComponents.ESSENCE_STORAGE, BloodTestTubeItem.DEFAULT_DATA).component(ModDataComponents.EMPTY_ITEM, ModItems.TEST_TUBE)));
    public static final ItemRegistryEntry<Item> BLACKSMITH_GAVEL_HEAD = HELPER.register("blacksmith_gavel_head", () -> new Item(new Item.Properties().stacksTo(16)));
    private static final float GAVEL_DAMAGE = 4.0F;
    private static final float GAVEL_SPEED = -3.2F;
    public static final ItemRegistryEntry<PickaxeItem> WOODEN_BLACKSMITH_GAVEL = HELPER.register("wooden_blacksmith_gavel", () -> new PickaxeItem(Tiers.WOOD, new Item.Properties().attributes(DiggerItem.createAttributes(Tiers.WOOD, GAVEL_DAMAGE, GAVEL_SPEED)).stacksTo(1).component(ModDataComponents.RITUAL_STARTER, RitualStarter.BLACKSMITH_GAVEL)));
    public static final ItemRegistryEntry<PickaxeItem> STONE_BLACKSMITH_GAVEL = HELPER.register("stone_blacksmith_gavel", () -> new PickaxeItem(Tiers.STONE, new Item.Properties().attributes(DiggerItem.createAttributes(Tiers.STONE, GAVEL_DAMAGE, GAVEL_SPEED)).stacksTo(1).component(ModDataComponents.RITUAL_STARTER, RitualStarter.BLACKSMITH_GAVEL)));
    public static final ItemRegistryEntry<PickaxeItem> GOLDEN_BLACKSMITH_GAVEL = HELPER.register("golden_blacksmith_gavel", () -> new PickaxeItem(Tiers.GOLD, new Item.Properties().attributes(DiggerItem.createAttributes(Tiers.GOLD, GAVEL_DAMAGE, GAVEL_SPEED)).stacksTo(1).component(ModDataComponents.RITUAL_STARTER, RitualStarter.BLACKSMITH_GAVEL)));
    public static final ItemRegistryEntry<PickaxeItem> IRON_BLACKSMITH_GAVEL = HELPER.register("iron_blacksmith_gavel", () -> new PickaxeItem(Tiers.IRON, new Item.Properties().attributes(DiggerItem.createAttributes(Tiers.IRON, GAVEL_DAMAGE, GAVEL_SPEED)).stacksTo(1).component(ModDataComponents.RITUAL_STARTER, RitualStarter.BLACKSMITH_GAVEL)));
    public static final ItemRegistryEntry<PickaxeItem> DIAMOND_BLACKSMITH_GAVEL = HELPER.register("diamond_blacksmith_gavel", () -> new PickaxeItem(Tiers.DIAMOND, new Item.Properties().attributes(DiggerItem.createAttributes(Tiers.DIAMOND, GAVEL_DAMAGE, GAVEL_SPEED)).stacksTo(1).component(ModDataComponents.RITUAL_STARTER, RitualStarter.BLACKSMITH_GAVEL)));
    public static final ItemRegistryEntry<PickaxeItem> NETHERITE_BLACKSMITH_GAVEL = HELPER.register("netherite_blacksmith_gavel", () -> new PickaxeItem(Tiers.NETHERITE, new Item.Properties().attributes(DiggerItem.createAttributes(Tiers.NETHERITE, GAVEL_DAMAGE, GAVEL_SPEED)).stacksTo(1).fireResistant().component(ModDataComponents.RITUAL_STARTER, RitualStarter.BLACKSMITH_GAVEL)));
    public static final ItemRegistryEntry<PickaxeItem> DEORUM_BLACKSMITH_GAVEL = HELPER.register("deorum_blacksmith_gavel", () -> new PickaxeItem(ModTiers.DEORUM, new Item.Properties().attributes(DiggerItem.createAttributes(ModTiers.DEORUM, GAVEL_DAMAGE, GAVEL_SPEED)).component(DataComponents.UNBREAKABLE, new Unbreakable(true)).stacksTo(1).component(ModDataComponents.RITUAL_STARTER, RitualStarter.BLACKSMITH_GAVEL)));
    public static final ItemRegistryEntry<Item> STELLARITE_PIECE = HELPER.register("stellarite_piece", () -> new Item(new Item.Properties()));
    public static final ItemRegistryEntry<Item> DARK_NETHER_STAR = HELPER.register("dark_nether_star", () -> new Item(new Item.Properties().rarity(Rarity.RARE).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)));
    public static final ItemRegistryEntry<Item> TERRASTOMP_PRISM = HELPER.register("terrastomp_prism", () -> new Item(new Item.Properties()));
    public static final ItemRegistryEntry<Item> SEA_PRISM = HELPER.register("sea_prism", () -> new Item(new Item.Properties()));
    public static final ItemRegistryEntry<Item> WHIRLWIND_PRISM = HELPER.register("whirlwind_prism", () -> new WhirlwindPrismItem(new Item.Properties()));
    public static final ItemRegistryEntry<SmelterPrismItem> SMELTER_PRISM = HELPER.register("smelter_prism", () -> new SmelterPrismItem(new Item.Properties().durability(200)));
    public static final ItemRegistryEntry<CapacityBucketItem> EDELWOOD_BUCKET = HELPER.register("edelwood_bucket", () -> new CapacityBucketItem(Fluids.EMPTY, BucketFamily.EDELWOOD_BUCKET, new Item.Properties().stacksTo(16)));
    public static final ItemRegistryEntry<CapacityBucketItem> EDELWOOD_WATER_BUCKET = HELPER.register("edelwood_water_bucket", () -> new CapacityBucketItem(Fluids.WATER, BucketFamily.EDELWOOD_BUCKET, new Item.Properties().stacksTo(1).component(ModDataComponents.BUCKET_CAPACITY, 4).component(ModDataComponents.STORED_FLUID_AMOUNT, 1)));
    public static final ItemRegistryEntry<CapacityBucketItem> EDELWOOD_LAVA_BUCKET = HELPER.register("edelwood_lava_bucket", () -> new CapacityBucketItem(Fluids.LAVA, BucketFamily.EDELWOOD_BUCKET, new Item.Properties().stacksTo(1).component(ModDataComponents.BUCKET_CAPACITY, 3).component(ModDataComponents.STORED_FLUID_AMOUNT, 1)));
    public static final ItemRegistryEntry<CapacityMilkBucketItem> EDELWOOD_MILK_BUCKET = HELPER.register("edelwood_milk_bucket", () -> new CapacityMilkBucketItem(BucketFamily.EDELWOOD_BUCKET, new Item.Properties().stacksTo(1).component(ModDataComponents.BUCKET_CAPACITY, 4).component(ModDataComponents.STORED_FLUID_AMOUNT, 1)));
    public static final ItemRegistryEntry<SolidCapacityBucketItem> EDELWOOD_POWDER_SNOW_BUCKET = HELPER.register("edelwood_powder_snow_bucket", () -> new SolidCapacityBucketItem(Blocks.POWDER_SNOW, SoundEvents.BUCKET_EMPTY_POWDER_SNOW, BucketFamily.EDELWOOD_BUCKET, new Item.Properties().stacksTo(1).component(ModDataComponents.BUCKET_CAPACITY, 3).component(ModDataComponents.STORED_FLUID_AMOUNT, 1)));
    public static final ItemRegistryEntry<ModArrowItem> BOOM_ARROW = HELPER.register("boom_arrow", () -> new ModArrowItem(new Item.Properties()));
    public static final ItemRegistryEntry<ModArrowItem> DRACO_ARCANUS_ARROW = HELPER.register("draco_arcanus_arrow", () -> new ModArrowItem(new Item.Properties()));
    public static final ItemRegistryEntry<EdelwoodOilItem> EDELWOOD_OIL = HELPER.register("edelwood_oil", () -> new EdelwoodOilItem(new Item.Properties().stacksTo(16)));
    public static final ItemRegistryEntry<Item> APPLY_MODIFIER_SMITHING_TEMPLATE = HELPER.register("apply_modifier_smithing_template", SmithingTemplateConstants::createApplyModifierTemplate);
    public static final ItemRegistryEntry<Item> OMEGA_ARCOIN = HELPER.register("omega_arcoin", () -> new Item(new Item.Properties()));
    public static final ItemRegistryEntry<BoatItem> AURUM_BOAT = HELPER.register("aurum_boat", () -> new ModBoatItem(false, ModBoat.Type.AURUM, new Item.Properties().stacksTo(1)));
    public static final ItemRegistryEntry<BoatItem> AURUM_CHEST_BOAT = HELPER.register("aurum_chest_boat", () -> new ModBoatItem(true, ModBoat.Type.AURUM, new Item.Properties().stacksTo(1)));
    public static final ItemRegistryEntry<BoatItem> EDELWOOD_BOAT = HELPER.register("edelwood_boat", () -> new ModBoatItem(false, ModBoat.Type.EDELWOOD, new Item.Properties().stacksTo(1)));
    public static final ItemRegistryEntry<BoatItem> EDELWOOD_CHEST_BOAT = HELPER.register("edelwood_chest_boat", () -> new ModBoatItem(true, ModBoat.Type.EDELWOOD, new Item.Properties().stacksTo(1)));
    //public static final ItemRegistryEntry<BoatItem> FUNGYSS_BOAT = HELPER.register("fungyss_boat", () -> new ModBoatItem(false, ModBoat.Type.FUNGYSS, new Item.Properties().stacksTo(1)));
    //public static final ItemRegistryEntry<BoatItem> FUNGYSS_CHEST_BOAT = HELPER.register("fungyss_chest_boat", () -> new ModBoatItem(true, ModBoat.Type.FUNGYSS, new Item.Properties().stacksTo(1)));

    public static final ItemRegistryEntry<EctoplasmExtractorItem> ECTO_BLASTER = HELPER.register("ecto_blaster", () -> new EctoplasmExtractorItem(new Item.Properties().stacksTo(1).component(ModDataComponents.ESSENCE_STORAGE, EssenceStorage.createEmpty(EssenceType.ECTOPLASM, 1500))));
    public static final ItemRegistryEntry<MagicWandItem> MAGIC_WAND = HELPER.register("magic_wand", () -> new MagicWandItem(new Item.Properties().stacksTo(1).component(ModDataComponents.SHOWS_AUREAL_METER, Unit.INSTANCE).component(ModDataComponents.AUREAL_COST, new AurealCost(5)).component(ModDataComponents.WAND_PARTS, new WandParts(new WandPart(Component.literal("Aurum Wood"), new WandStats(20, 0, 0)), new WandPart(Component.literal("Deorum"), new WandStats(0, 10, 0)), new WandPart(Component.literal("Arcane Crystal"), new WandStats(0, 0, 100))))));
    public static final ItemRegistryEntry<MagicWandItem> OAK_WAND = registerWand("oak_wand");
    public static final ItemRegistryEntry<MagicWandItem> SPRUCE_WAND = registerWand("spruce_wand");
    public static final ItemRegistryEntry<MagicWandItem> BIRCH_WAND = registerWand("birch_wand");
    public static final ItemRegistryEntry<MagicWandItem> JUNGLE_WAND = registerWand("jungle_wand");
    public static final ItemRegistryEntry<MagicWandItem> ACACIA_WAND = registerWand("acacia_wand");
    public static final ItemRegistryEntry<MagicWandItem> DARK_OAK_WAND = registerWand("dark_oak_wand");
    public static final ItemRegistryEntry<MagicWandItem> MANGROVE_WAND = registerWand("mangrove_wand");
    public static final ItemRegistryEntry<MagicWandItem> CHERRY_WAND = registerWand("cherry_wand");
    public static final ItemRegistryEntry<MagicWandItem> BAMBOO_WAND = registerWand("bamboo_wand");
    public static final ItemRegistryEntry<MagicWandItem> CRIMSON_WAND = registerWand("crimson_wand");
    public static final ItemRegistryEntry<MagicWandItem> WARPED_WAND = registerWand("warped_wand");
    public static final ItemRegistryEntry<MagicWandItem> AURUM_WAND = registerWand("aurum_wand");
    public static final ItemRegistryEntry<MagicWandItem> EDELWOOD_WAND = registerWand("edelwood_wand");
    public static final List<ItemRegistryEntry<MagicWandItem>> WANDS = List.of(OAK_WAND, SPRUCE_WAND, BIRCH_WAND, JUNGLE_WAND, ACACIA_WAND, DARK_OAK_WAND, MANGROVE_WAND, CHERRY_WAND, BAMBOO_WAND, CRIMSON_WAND, WARPED_WAND, AURUM_WAND, EDELWOOD_WAND);
    public static final ItemRegistryEntry<Item> DRACO_ARCANUS_STAFF = HELPER.register("draco_arcanus_staff", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final ItemRegistryEntry<Item> DRACO_ARCANUS_SWORD = HELPER.register("draco_arcanus_sword", () -> new SwordItem(ModTiers.DRACO_ARCANUS, new Item.Properties().attributes(SwordItem.createAttributes(ModTiers.DRACO_ARCANUS, 4.0F, -2.2F)).fireResistant()));
    public static final ItemRegistryEntry<Item> DRACO_ARCANUS_SHOVEL = HELPER.register("draco_arcanus_shovel", () -> new ShovelItem(ModTiers.DRACO_ARCANUS, new Item.Properties().attributes(DiggerItem.createAttributes(ModTiers.DRACO_ARCANUS, 2.5F, -2.8F)).fireResistant()));
    public static final ItemRegistryEntry<Item> DRACO_ARCANUS_PICKAXE = HELPER.register("draco_arcanus_pickaxe", () -> new PickaxeItem(ModTiers.DRACO_ARCANUS, new Item.Properties().attributes(DiggerItem.createAttributes(ModTiers.DRACO_ARCANUS, 2.0F, -2.6F)).fireResistant()));
    public static final ItemRegistryEntry<Item> DRACO_ARCANUS_AXE = HELPER.register("draco_arcanus_axe", () -> new AxeItem(ModTiers.DRACO_ARCANUS, new Item.Properties().attributes(DiggerItem.createAttributes(ModTiers.DRACO_ARCANUS, 6.0F, -2.8F)).fireResistant()));
    public static final ItemRegistryEntry<Item> DRACO_ARCANUS_HOE = HELPER.register("draco_arcanus_hoe", () -> new HoeItem(ModTiers.DRACO_ARCANUS, new Item.Properties().attributes(DiggerItem.createAttributes(ModTiers.DRACO_ARCANUS, -4.0F, 1.0F)).fireResistant()));
    public static final ItemRegistryEntry<Item> DRACO_ARCANUS_SCEPTER = HELPER.register("draco_arcanus_scepter", () -> new DracoArcanusScepterItem(new Item.Properties().stacksTo(1)));
    public static final ItemRegistryEntry<Item> DEORUM_SWORD = HELPER.register("deorum_sword", () -> new SwordItem(ModTiers.DEORUM, new Item.Properties().component(DataComponents.UNBREAKABLE, new Unbreakable(true)).attributes(SwordItem.createAttributes(ModTiers.DEORUM, 3.0F, -2.4F))));
    public static final ItemRegistryEntry<Item> DEORUM_SHOVEL = HELPER.register("deorum_shovel", () -> new ShovelItem(ModTiers.DEORUM, new Item.Properties().component(DataComponents.UNBREAKABLE, new Unbreakable(true)).attributes(DiggerItem.createAttributes(ModTiers.DEORUM, 1.5F, -3.0F))));
    public static final ItemRegistryEntry<Item> DEORUM_PICKAXE = HELPER.register("deorum_pickaxe", () -> new PickaxeItem(ModTiers.DEORUM, new Item.Properties().component(DataComponents.UNBREAKABLE, new Unbreakable(true)).attributes(DiggerItem.createAttributes(ModTiers.DEORUM, 1.0F, -2.8F))));
    public static final ItemRegistryEntry<Item> DEORUM_AXE = HELPER.register("deorum_axe", () -> new AxeItem(ModTiers.DEORUM, new Item.Properties().component(DataComponents.UNBREAKABLE, new Unbreakable(true)).attributes(DiggerItem.createAttributes(ModTiers.DEORUM, 5.0F, -3.0F))));
    public static final ItemRegistryEntry<Item> DEORUM_HOE = HELPER.register("deorum_hoe", () -> new HoeItem(ModTiers.DEORUM, new Item.Properties().component(DataComponents.UNBREAKABLE, new Unbreakable(true)).attributes(DiggerItem.createAttributes(ModTiers.DEORUM, -3.0F, 0.0F))));
    public static final ItemRegistryEntry<Item> DRACO_ARCANUS_HELMET = HELPER.register("draco_arcanus_helmet", () -> new ArmorItem(FAArmorMaterials.DRACO_ARCANUS, ArmorItem.Type.HELMET, new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(40))));
    public static final ItemRegistryEntry<Item> DRACO_ARCANUS_CHESTPLATE = HELPER.register("draco_arcanus_chestplate", () -> new ArmorItem(FAArmorMaterials.DRACO_ARCANUS, ArmorItem.Type.CHESTPLATE, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(40))));
    public static final ItemRegistryEntry<Item> DRACO_ARCANUS_LEGGINGS = HELPER.register("draco_arcanus_leggings", () -> new ArmorItem(FAArmorMaterials.DRACO_ARCANUS, ArmorItem.Type.LEGGINGS, new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(40))));
    public static final ItemRegistryEntry<Item> DRACO_ARCANUS_BOOTS = HELPER.register("draco_arcanus_boots", () -> new ArmorItem(FAArmorMaterials.DRACO_ARCANUS, ArmorItem.Type.BOOTS, new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(40))));
    public static final ItemRegistryEntry<Item> TYR_HELMET = HELPER.register("tyr_helmet", () -> new ArmorItem(FAArmorMaterials.TYR, ArmorItem.Type.HELMET, new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(42))));
    public static final ItemRegistryEntry<Item> TYR_CHESTPLATE = HELPER.register("tyr_chestplate", () -> new ArmorItem(FAArmorMaterials.TYR, ArmorItem.Type.CHESTPLATE, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(42))));
    public static final ItemRegistryEntry<Item> TYR_LEGGINGS = HELPER.register("tyr_leggings", () -> new ArmorItem(FAArmorMaterials.TYR, ArmorItem.Type.LEGGINGS, new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(42))));
    public static final ItemRegistryEntry<Item> TYR_BOOTS = HELPER.register("tyr_boots", () -> new ArmorItem(FAArmorMaterials.TYR, ArmorItem.Type.BOOTS, new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(42))));
    public static final ItemRegistryEntry<Item> MORTEM_HELMET = HELPER.register("mortem_helmet", () -> new ArmorItem(FAArmorMaterials.MORTEM, ArmorItem.Type.HELMET, new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(40))));
    public static final ItemRegistryEntry<Item> MORTEM_CHESTPLATE = HELPER.register("mortem_chestplate", () -> new ArmorItem(FAArmorMaterials.MORTEM, ArmorItem.Type.CHESTPLATE, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(40))));
    public static final ItemRegistryEntry<Item> MORTEM_LEGGINGS = HELPER.register("mortem_leggings", () -> new ArmorItem(FAArmorMaterials.MORTEM, ArmorItem.Type.LEGGINGS, new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(40))));
    public static final ItemRegistryEntry<Item> MORTEM_BOOTS = HELPER.register("mortem_boots", () -> new ArmorItem(FAArmorMaterials.MORTEM, ArmorItem.Type.BOOTS, new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(40))));

    public static final ItemRegistryEntry<CandelabraItem> STONE_CANDELABRA = HELPER.register("stone_candelabra", () -> new CandelabraItem(ModBlocks.STONE_CANDELABRA.get(), ModBlocks.WALL_STONE_CANDELABRA.get(), ModBlocks.HANGING_STONE_CANDELABRA, new Item.Properties()));
    public static final ItemRegistryEntry<CandelabraItem> IRON_CANDELABRA = HELPER.register("iron_candelabra", () -> new CandelabraItem(ModBlocks.IRON_CANDELABRA.get(), ModBlocks.WALL_IRON_CANDELABRA.get(), ModBlocks.HANGING_IRON_CANDELABRA, new Item.Properties()));
    public static final ItemRegistryEntry<CandelabraItem> DEORUM_CANDELABRA = HELPER.register("deorum_candelabra", () -> new CandelabraItem(ModBlocks.DEORUM_CANDELABRA.get(), ModBlocks.WALL_DEORUM_CANDELABRA.get(), ModBlocks.HANGING_DEORUM_CANDELABRA, new Item.Properties()));
    public static final ItemRegistryEntry<PurifyingSoapItem> PURIFYING_SOAP = HELPER.register("purifying_soap", () -> new PurifyingSoapItem(new Item.Properties().stacksTo(1)));
    public static final ItemRegistryEntry<WetPurifyingSoapItem> WET_PURIFYING_SOAP = HELPER.register("wet_purifying_soap", () -> new WetPurifyingSoapItem(new Item.Properties().stacksTo(1)));
    public static final ItemRegistryEntry<ObsidianSkullShieldItem> OBSIDIAN_SKULL_SHIELD = HELPER.register("obsidian_skull_shield", () -> new ObsidianSkullShieldItem(new Item.Properties().durability(1008).rarity(Rarity.UNCOMMON).fireResistant()));
    public static final ItemRegistryEntry<ForbiddenmiconItem> FORBIDDENMICON = HELPER.register("forbiddenmicon", () -> new ForbiddenmiconItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final ItemRegistryEntry<EdelwoodMobBucketItem> EDELWOOD_PUFFERFISH_BUCKET = HELPER.register("edelwood_pufferfish_bucket", () -> new EdelwoodMobBucketItem(() -> EntityType.PUFFERFISH, Fluids.WATER, () -> SoundEvents.BUCKET_EMPTY_FISH, BucketFamily.EDELWOOD_BUCKET, new Item.Properties().stacksTo(1)));
    public static final ItemRegistryEntry<EdelwoodMobBucketItem> EDELWOOD_SALMON_BUCKET = HELPER.register("edelwood_salmon_bucket", () -> new EdelwoodMobBucketItem(() -> EntityType.SALMON, Fluids.WATER, () -> SoundEvents.BUCKET_EMPTY_FISH, BucketFamily.EDELWOOD_BUCKET, new Item.Properties().stacksTo(1)));
    public static final ItemRegistryEntry<EdelwoodMobBucketItem> EDELWOOD_COD_BUCKET = HELPER.register("edelwood_cod_bucket", () -> new EdelwoodMobBucketItem(() -> EntityType.COD, Fluids.WATER, () -> SoundEvents.BUCKET_EMPTY_FISH, BucketFamily.EDELWOOD_BUCKET, new Item.Properties().stacksTo(1)));
    public static final ItemRegistryEntry<EdelwoodMobBucketItem> EDELWOOD_TROPICAL_FISH_BUCKET = HELPER.register("edelwood_tropical_fish_bucket", () -> new EdelwoodMobBucketItem(() -> EntityType.TROPICAL_FISH, Fluids.WATER, () -> SoundEvents.BUCKET_EMPTY_FISH, BucketFamily.EDELWOOD_BUCKET, new Item.Properties().stacksTo(1)));
    public static final ItemRegistryEntry<EdelwoodMobBucketItem> EDELWOOD_BAT_BUCKET = HELPER.register("edelwood_bat_bucket", () -> new EdelwoodMobBucketItem(() -> EntityType.BAT, Fluids.EMPTY, null, BucketFamily.EDELWOOD_BUCKET, new Item.Properties().stacksTo(1)));
    public static final ItemRegistryEntry<EdelwoodMobBucketItem> EDELWOOD_SQUID_BUCKET = HELPER.register("edelwood_squid_bucket", () -> new EdelwoodMobBucketItem(() -> EntityType.SQUID, Fluids.WATER, () -> SoundEvents.BUCKET_EMPTY_FISH, BucketFamily.EDELWOOD_BUCKET, new Item.Properties().stacksTo(1)));
    public static final ItemRegistryEntry<EdelwoodMobBucketItem> EDELWOOD_GLOW_SQUID_BUCKET = HELPER.register("edelwood_glow_squid_bucket", () -> new EdelwoodMobBucketItem(() -> EntityType.GLOW_SQUID, Fluids.WATER, () -> SoundEvents.BUCKET_EMPTY_FISH, BucketFamily.EDELWOOD_BUCKET, new Item.Properties().stacksTo(1)));
    public static final ItemRegistryEntry<EdelwoodMobBucketItem> EDELWOOD_BEE_BUCKET = HELPER.register("edelwood_bee_bucket", () -> new EdelwoodMobBucketItem(() -> EntityType.BEE, Fluids.EMPTY, null, BucketFamily.EDELWOOD_BUCKET, new Item.Properties().stacksTo(1)));
    public static final ItemRegistryEntry<EdelwoodMobBucketItem> EDELWOOD_MAGMA_CUBE_BUCKET = HELPER.register("edelwood_magma_cube_bucket", () -> new EdelwoodMobBucketItem(() -> EntityType.MAGMA_CUBE, Fluids.EMPTY, null, BucketFamily.EDELWOOD_BUCKET, new Item.Properties().stacksTo(1)));
    public static final ItemRegistryEntry<EdelwoodMobBucketItem> EDELWOOD_STRIDER_BUCKET = HELPER.register("edelwood_strider_bucket", () -> new EdelwoodMobBucketItem(() -> EntityType.STRIDER, Fluids.LAVA, null, BucketFamily.EDELWOOD_BUCKET, new Item.Properties().stacksTo(1)));
    public static final ItemRegistryEntry<EdelwoodMobBucketItem> EDELWOOD_SLIME_BUCKET = HELPER.register("edelwood_slime_bucket", () -> new EdelwoodMobBucketItem(() -> EntityType.SLIME, Fluids.EMPTY, null, BucketFamily.EDELWOOD_BUCKET, new Item.Properties().stacksTo(1)));
    public static final ItemRegistryEntry<EdelwoodMobBucketItem> EDELWOOD_CHICKEN_BUCKET = HELPER.register("edelwood_chicken_bucket", () -> new EdelwoodMobBucketItem(() -> EntityType.CHICKEN, Fluids.EMPTY, null, BucketFamily.EDELWOOD_BUCKET, new Item.Properties().stacksTo(1)));
    public static final ItemRegistryEntry<EdelwoodMobBucketItem> EDELWOOD_AXOLOTL_BUCKET = HELPER.register("edelwood_axolotl_bucket", () -> new EdelwoodMobBucketItem(() -> EntityType.AXOLOTL, Fluids.WATER, () -> SoundEvents.BUCKET_EMPTY_AXOLOTL, BucketFamily.EDELWOOD_BUCKET, new Item.Properties().stacksTo(1)));
    public static final ItemRegistryEntry<EdelwoodMobBucketItem> EDELWOOD_ALLAY_BUCKET = HELPER.register("edelwood_allay_bucket", () -> new EdelwoodMobBucketItem(() -> EntityType.ALLAY, Fluids.EMPTY, null, BucketFamily.EDELWOOD_BUCKET, new Item.Properties().stacksTo(1)));
    public static final ItemRegistryEntry<EdelwoodSoupBucketItem> EDELWOOD_MUSHROOM_STEW_BUCKET = HELPER.register("edelwood_mushroom_stew_bucket", () -> new EdelwoodSoupBucketItem(() -> Items.MUSHROOM_STEW, BucketFamily.EDELWOOD_BUCKET, new Item.Properties().stacksTo(1).food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).build()).component(ModDataComponents.BUCKET_CAPACITY, EdelwoodSoupBucketItem.CAPACITY).component(ModDataComponents.STORED_FLUID_AMOUNT, 1)));
    public static final ItemRegistryEntry<EdelwoodSoupBucketItem> EDELWOOD_BEETROOT_SOUP_BUCKET = HELPER.register("edelwood_beetroot_soup_bucket", () -> new EdelwoodSoupBucketItem(() -> Items.BEETROOT_SOUP, BucketFamily.EDELWOOD_BUCKET, new Item.Properties().stacksTo(1).food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).build()).component(ModDataComponents.BUCKET_CAPACITY, EdelwoodSoupBucketItem.CAPACITY).component(ModDataComponents.STORED_FLUID_AMOUNT, 1)));
    public static final ItemRegistryEntry<EdelwoodSoupBucketItem> EDELWOOD_BAT_SOUP_BUCKET = HELPER.register("edelwood_bat_soup_bucket", () -> new EdelwoodSoupBucketItem(ModItems.BAT_SOUP, BucketFamily.EDELWOOD_BUCKET, new Item.Properties().stacksTo(1).food(ModFoods.BAT_SOUP).component(ModDataComponents.BUCKET_CAPACITY, EdelwoodSoupBucketItem.CAPACITY).component(ModDataComponents.STORED_FLUID_AMOUNT, 1)));
    public static final ItemRegistryEntry<EdelwoodSuspiciousStewBucketItem> EDELWOOD_SUSPICIOUS_STEW_BUCKET = HELPER.register("edelwood_suspicious_stew_bucket", () -> new EdelwoodSuspiciousStewBucketItem(BucketFamily.EDELWOOD_BUCKET, new Item.Properties().stacksTo(1).food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).alwaysEdible().build()).component(DataComponents.SUSPICIOUS_STEW_EFFECTS, SuspiciousStewEffects.EMPTY)));
    public static final ItemRegistryEntry<PickaxeItem> SLIMEC_PICKAXE = HELPER.register("slimec_pickaxe", () -> new PickaxeItem(ModTiers.SLIMEC, new Item.Properties().attributes(DiggerItem.createAttributes(ModTiers.SLIMEC, 1.0F, -2.5F))));
    public static final ItemRegistryEntry<Item> CHERRY = HELPER.register("cherry", () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.4F).build())));
    public static final ItemRegistryEntry<Item> CLOTH = HELPER.register("cloth", () -> new Item(new Item.Properties()));
    public static final ItemRegistryEntry<Item> ROTTEN_LEATHER = HELPER.register("rotten_leather", () -> new Item(new Item.Properties()));

    private static ItemRegistryEntry<MagicWandItem> registerWand(String name) {
        return HELPER.register(name, () -> new MagicWandItem(new Item.Properties().stacksTo(1).component(ModDataComponents.SHOWS_AUREAL_METER, Unit.INSTANCE).component(ModDataComponents.AUREAL_COST, new AurealCost(5))));
    }
}
