package com.stal111.forbidden_arcanus.data.hephaestus_forge.rituals;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.common.block.entity.forge.TierPredicate;
import com.stal111.forbidden_arcanus.common.block.entity.forge.circle.MagicCircleType;
import com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssencesDefinition;
import com.stal111.forbidden_arcanus.common.block.entity.forge.ritual.Ritual;
import com.stal111.forbidden_arcanus.common.block.entity.forge.ritual.RitualRequirements;
import com.stal111.forbidden_arcanus.common.block.entity.forge.ritual.result.CreateItemResult;
import com.stal111.forbidden_arcanus.common.block.entity.forge.ritual.result.RitualResult;
import com.stal111.forbidden_arcanus.common.block.entity.forge.ritual.result.TransmuteInputResult;
import com.stal111.forbidden_arcanus.common.block.entity.forge.ritual.result.UpgradeTierResult;
import com.stal111.forbidden_arcanus.common.item.enhancer.EnhancerDefinition;
import com.stal111.forbidden_arcanus.core.init.ModBlocks;
import com.stal111.forbidden_arcanus.core.init.ModItems;
import com.stal111.forbidden_arcanus.core.registry.FARegistries;
import com.stal111.forbidden_arcanus.data.enhancer.ModEnhancerDefinitions;
import com.stal111.forbidden_arcanus.data.hephaestus_forge.ModMagicCircles;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.valhelsia.valhelsia_core.api.common.registry.helper.datapack.DatapackRegistryClass;
import net.valhelsia.valhelsia_core.api.common.registry.helper.datapack.DatapackRegistryHelper;

import java.util.function.UnaryOperator;

/**
 * @author stal111
 * @since 2023-04-29
 */
public class ModRituals extends DatapackRegistryClass<Ritual> {

    public static final DatapackRegistryHelper<Ritual> HELPER = ForbiddenArcanus.REGISTRY_MANAGER.getHelper(FARegistries.RITUAL);

    public static final ResourceKey<Ritual> ETERNAL_STELLA = HELPER.createKey("eternal_stella");
    public static final ResourceKey<Ritual> CORRUPTED_ARCANE_CRYSTAL_BLOCK = HELPER.createKey("corrupted_arcane_crystal_block");
    public static final ResourceKey<Ritual> AUREALIC_OBSIDIAN_SKULL = HELPER.createKey("aurealic_obsidian_skull");
    public static final ResourceKey<Ritual> ETERNAL_OBSIDIAN_SKULL = HELPER.createKey("eternal_obsidian_skull");
    public static final ResourceKey<Ritual> TERRASTOMP_PRISM = HELPER.createKey("terrastomp_prism");
    public static final ResourceKey<Ritual> SEA_PRISM = HELPER.createKey("sea_prism");
    public static final ResourceKey<Ritual> WHIRLWIND_PRISM = HELPER.createKey("whirlwind_prism");
    public static final ResourceKey<Ritual> SMELTER_PRISM = HELPER.createKey("smelter_prism");
    public static final ResourceKey<Ritual> FERROGNETIC_MIXTURE = HELPER.createKey("ferrognetic_mixture");
    public static final ResourceKey<Ritual> QUANTUM_CATCHER = HELPER.createKey("quantum_catcher");
    public static final ResourceKey<Ritual> BOSS_CATCHER = HELPER.createKey("boss_catcher");
    public static final ResourceKey<Ritual> QUANTUM_INJECTOR = HELPER.createKey("quantum_injector");
    public static final ResourceKey<Ritual> SOUL_BINDING_CRYSTAL = HELPER.createKey("soul_binding_crystal");

    public static final ResourceKey<Ritual> DRACO_ARCANUS_HELMET = HELPER.createKey("draco_arcanus_helmet");
    public static final ResourceKey<Ritual> DRACO_ARCANUS_CHESTPLATE = HELPER.createKey("draco_arcanus_chestplate");
    public static final ResourceKey<Ritual> DRACO_ARCANUS_LEGGINGS = HELPER.createKey("draco_arcanus_leggings");
    public static final ResourceKey<Ritual> DRACO_ARCANUS_BOOTS = HELPER.createKey("draco_arcanus_boots");
    public static final ResourceKey<Ritual> DRACO_ARCANUS_SWORD = HELPER.createKey("draco_arcanus_sword");
    public static final ResourceKey<Ritual> DRACO_ARCANUS_SHOVEL = HELPER.createKey("draco_arcanus_shovel");
    public static final ResourceKey<Ritual> DRACO_ARCANUS_PICKAXE = HELPER.createKey("draco_arcanus_pickaxe");
    public static final ResourceKey<Ritual> DRACO_ARCANUS_AXE = HELPER.createKey("draco_arcanus_axe");
    public static final ResourceKey<Ritual> DRACO_ARCANUS_HOE = HELPER.createKey("draco_arcanus_hoe");
    public static final ResourceKey<Ritual> DRACO_ARCANUS_SCEPTER = HELPER.createKey("draco_arcanus_scepter");
    public static final ResourceKey<Ritual> DEORUM_SWORD = HELPER.createKey("deorum_sword");
    public static final ResourceKey<Ritual> DEORUM_SHOVEL = HELPER.createKey("deorum_shovel");
    public static final ResourceKey<Ritual> DEORUM_PICKAXE = HELPER.createKey("deorum_pickaxe");
    public static final ResourceKey<Ritual> DEORUM_AXE = HELPER.createKey("deorum_axe");
    public static final ResourceKey<Ritual> DEORUM_HOE = HELPER.createKey("deorum_hoe");
    public static final ResourceKey<Ritual> DEORUM_BLACKSMITH_GAVEL = HELPER.createKey("deorum_blacksmith_gavel");

    public static final ResourceKey<Ritual> TYR_HELMET = HELPER.createKey("tyr_helmet");
    public static final ResourceKey<Ritual> TYR_CHESTPLATE = HELPER.createKey("tyr_chestplate");
    public static final ResourceKey<Ritual> TYR_LEGGINGS = HELPER.createKey("tyr_leggings");
    public static final ResourceKey<Ritual> TYR_BOOTS = HELPER.createKey("tyr_boots");

    public static final ResourceKey<Ritual> UPGRADE_TIER_2 = HELPER.createKey("upgrade_tier_2");
    public static final ResourceKey<Ritual> UPGRADE_TIER_3 = HELPER.createKey("upgrade_tier_3");
    public static final ResourceKey<Ritual> UPGRADE_TIER_4 = HELPER.createKey("upgrade_tier_4");
    public static final ResourceKey<Ritual> UPGRADE_TIER_5 = HELPER.createKey("upgrade_tier_5");

    private HolderGetter<MagicCircleType> magicCircleLookup;

    public ModRituals(BootstrapContext<Ritual> context) {
        super(context);
    }

    @Override
    public void init(BootstrapContext<Ritual> context) {
        this.magicCircleLookup = context.lookup(FARegistries.MAGIC_CIRCLE);
    }

    @Override
    public void bootstrap(BootstrapContext<Ritual> context) {
        var enhancerLookup = context.lookup(FARegistries.ENHANCER_DEFINITION);

        Holder<EnhancerDefinition> elementarium = enhancerLookup.getOrThrow(ModEnhancerDefinitions.ELEMENTARIUM);
        Holder<EnhancerDefinition> divinePact = enhancerLookup.getOrThrow(ModEnhancerDefinitions.DIVINE_PACT);

        // Requirements
        var eternalStella = this.requirements(EssencesDefinition.of(82, 1, 1000, 0), builder -> builder.tier(TierPredicate.min(3)));
        var terrastompPrism = this.requirements(EssencesDefinition.of(300, 9, 1500, 0), builder -> builder.tier(TierPredicate.min(2)).enhancer(elementarium));
        var seaPrism = this.requirements(EssencesDefinition.of(1000, 8, 2000, 0), builder -> builder.tier(TierPredicate.min(3)).enhancer(elementarium));
        var whirlwindPrism = this.requirements(EssencesDefinition.of(1000, 3, 2250, 0), builder -> builder.tier(TierPredicate.min(3)).enhancer(elementarium));
        var smelterPrism = this.requirements(EssencesDefinition.of(200, 4, 1250, 0), builder -> builder.enhancer(elementarium));
        var ferrogneticMixture = this.requirements(EssencesDefinition.of(100, 2, 1250, 0), UnaryOperator.identity());
        var quantumCatcher = this.requirements(EssencesDefinition.of(200, 5, 1200, 155), UnaryOperator.identity());
        var bossCatcher = this.requirements(EssencesDefinition.of(500, 10, 7500, 1200), builder -> builder.tier(TierPredicate.min(4)));
        var quantumInjector = this.requirements(EssencesDefinition.of(5000, 50, 3000, 1060), builder -> builder.tier(TierPredicate.min(3)));
        var soulBindingCrystal = this.requirements(EssencesDefinition.of(1500, 20, 375, 220), builder -> builder.tier(TierPredicate.min(4)).enhancer(divinePact));

        var dracoArcanusHelmet = this.requirements(EssencesDefinition.of(820, 6, 475, 420), builder -> builder.tier(TierPredicate.min(2)));
        var dracoArcanusChestplate = this.requirements(EssencesDefinition.of(1300, 9, 625, 760), builder -> builder.tier(TierPredicate.min(2)));
        var dracoArcanusLeggings = this.requirements(EssencesDefinition.of(1000, 7, 565, 540), builder -> builder.tier(TierPredicate.min(2)));
        var dracoArcanusBoots = this.requirements(EssencesDefinition.of(700, 5, 405, 370), builder -> builder.tier(TierPredicate.min(2)));

        var tyrHelmet = this.requirements(EssencesDefinition.of(4820, 40, 5930, 2450), builder -> builder.tier(TierPredicate.min(4)));
        var tyrChestplate = this.requirements(EssencesDefinition.of(6300, 60, 8080, 3420), builder -> builder.tier(TierPredicate.min(4)));
        var tyrLeggings = this.requirements(EssencesDefinition.of(5080, 50, 7620, 3010), builder -> builder.tier(TierPredicate.min(4)));
        var tyrBoots = this.requirements(EssencesDefinition.of(4460, 40, 5620, 2170), builder -> builder.tier(TierPredicate.min(4)));

        var arcaneGoldenTool = this.requirements(EssencesDefinition.of(100, 0, 0, 100), UnaryOperator.identity());

        var tier2 = this.requirements(EssencesDefinition.of(500, 10, 6000, 0), builder -> builder.tier(TierPredicate.exact(1)));
        var tier3 = this.requirements(EssencesDefinition.of(1000, 50, 9000, 0), builder -> builder.tier(TierPredicate.exact(2)));
        var tier4 = this.requirements(EssencesDefinition.of(2000, 100, 12000, 0), builder -> builder.tier(TierPredicate.exact(3)));
        var tier5 = this.requirements(EssencesDefinition.of(5000, 500, 20000, 0), builder -> builder.tier(TierPredicate.exact(4)));

        this.register(CORRUPTED_ARCANE_CRYSTAL_BLOCK, ModBlocks.CORRUPTED_ARCANE_CRYSTAL_BLOCK.get(), ModBlocks.ARCANE_CRYSTAL_BLOCK.get(), builder -> builder.input(Ingredient.of(ModItems.CORRUPT_SOUL.get()), 2).input(Ingredient.of(ModItems.DARK_MATTER.get()), 2).input(Ingredient.of(ModItems.CORRUPTI_DUST.get()), 2).requirements(this.requirements(EssencesDefinition.of(150, 6, 600, 0), UnaryOperator.identity())));
        this.register(AUREALIC_OBSIDIAN_SKULL, ModBlocks.AUREALIC_OBSIDIAN_SKULL.getSkull(), ModBlocks.OBSIDIAN_SKULL.getSkull(), builder -> builder.input(Ingredient.of(ModItems.ARCANE_CRYSTAL.get()), 2).input(Ingredient.of(ModItems.DEORUM_INGOT.get()), 2).requirements(this.requirements(EssencesDefinition.of(300, 5, 1000, 0), b -> b.tier(TierPredicate.min(2)))));
        this.register(ETERNAL_OBSIDIAN_SKULL, ModBlocks.ETERNAL_OBSIDIAN_SKULL.getSkull(), ModBlocks.AUREALIC_OBSIDIAN_SKULL.getSkull(), builder -> builder.input(Ingredient.of(ModItems.ETERNAL_STELLA.get())).input(Ingredient.of(ModItems.OBSIDIANSTEEL_INGOT.get()), 2).requirements(this.requirements(EssencesDefinition.of(800, 20, 3000, 600), b -> b.tier(TierPredicate.min(3)))));
        this.register(ETERNAL_STELLA, ModItems.ETERNAL_STELLA.get(), Items.DIAMOND, builder -> builder.input(Ingredient.of(ModItems.CONDENSED_EXPERIENCE), 3).input(Ingredient.of(ModItems.STELLARITE_PIECE)).requirements(eternalStella));
        this.register(TERRASTOMP_PRISM, ModItems.TERRASTOMP_PRISM.get(), Blocks.DIAMOND_BLOCK, builder -> builder.input(Ingredient.of(Items.FLINT), 2).input(Ingredient.of(Blocks.DRIPSTONE_BLOCK), 2).input(Ingredient.of(Blocks.POINTED_DRIPSTONE), 2).requirements(terrastompPrism));
        this.register(SEA_PRISM, ModItems.SEA_PRISM.get(), Items.HEART_OF_THE_SEA, builder -> builder.input(Ingredient.of(Items.PRISMARINE_SHARD), 2).input(Ingredient.of(Items.TURTLE_SCUTE), 2).input(Ingredient.of(Items.LAPIS_LAZULI), 2).requirements(seaPrism));
        this.register(WHIRLWIND_PRISM, ModItems.WHIRLWIND_PRISM.get(), Blocks.WHITE_WOOL, builder -> builder.input(Ingredient.of(ModItems.BAT_WING)).input(Ingredient.of(Items.FEATHER), 2).input(Ingredient.of(Items.PHANTOM_MEMBRANE), 3).requirements(whirlwindPrism));
        this.register(SMELTER_PRISM, ModItems.SMELTER_PRISM.get(), ModBlocks.ARCANE_CRYSTAL_BLOCK.get(), builder -> builder.input(Ingredient.of(Items.COAL), 2).input(Ingredient.of(Items.BLAZE_POWDER), 4).requirements(smelterPrism));
        this.register(FERROGNETIC_MIXTURE, ModItems.FERROGNETIC_MIXTURE.get(), Blocks.LODESTONE, builder -> builder.input(Ingredient.of(Items.CLAY_BALL), 2).input(Ingredient.of(ModItems.WAX), 2).input(Ingredient.of(Items.SLIME_BALL), 2).input(Ingredient.of(Items.IRON_INGOT)).requirements(ferrogneticMixture));
        this.register(QUANTUM_CATCHER, ModItems.QUANTUM_CATCHER.get(), ModBlocks.QUANTUM_CORE.get(), builder -> builder.input(Ingredient.of(ModItems.SPAWNER_SCRAP), 4).requirements(quantumCatcher));
        this.register(BOSS_CATCHER, ModItems.BOSS_CATCHER.get(), ModItems.QUANTUM_CATCHER.get(), builder -> builder.input(Ingredient.of(Items.NETHER_STAR)).input(Ingredient.of(ModItems.STELLARITE_PIECE), 3).requirements(bossCatcher));
        this.register(QUANTUM_INJECTOR, ModBlocks.QUANTUM_INJECTOR.get(), ModItems.MUNDABITUR_DUST.get(), builder -> builder.input(Ingredient.of(ModBlocks.QUANTUM_CORE.get()), 4).requirements(quantumInjector));
        this.register(SOUL_BINDING_CRYSTAL, ModItems.SOUL_BINDING_CRYSTAL.get(), Items.QUARTZ, builder -> builder.input(Ingredient.of(ModItems.SOUL)).input(Ingredient.of(ModItems.CORRUPT_SOUL)).input(Ingredient.of(ModItems.ENCHANTED_SOUL)).input(Ingredient.of(Items.AMETHYST_SHARD), 2).input(Ingredient.of(ModItems.ENDER_PEARL_FRAGMENT), 3).requirements(soulBindingCrystal));

        this.register(DRACO_ARCANUS_HELMET, new TransmuteInputResult(context.lookup(Registries.ITEM).getOrThrow(ModItems.DRACO_ARCANUS_HELMET.getKey())), Items.NETHERITE_HELMET, builder -> builder.input(Ingredient.of(ModItems.DRAGON_SCALE.get()), 2).input(Ingredient.of(ModItems.OBSIDIANSTEEL_INGOT.get()), 3).requirements(dracoArcanusHelmet));
        this.register(DRACO_ARCANUS_SWORD, new TransmuteInputResult(context.lookup(Registries.ITEM).getOrThrow(ModItems.DRACO_ARCANUS_SWORD.getKey())), Items.NETHERITE_SWORD, builder -> builder.input(Ingredient.of(ModItems.DRACO_ARCANUS_STAFF.get())).input(Ingredient.of(ModItems.DRAGON_SCALE.get()), 2).input(Ingredient.of(ModItems.OBSIDIANSTEEL_INGOT.get()), 2).requirements(dracoArcanusHelmet));
        this.register(DRACO_ARCANUS_SHOVEL, new TransmuteInputResult(context.lookup(Registries.ITEM).getOrThrow(ModItems.DRACO_ARCANUS_SHOVEL.getKey())), Items.NETHERITE_SHOVEL, builder -> builder.input(Ingredient.of(ModItems.DRACO_ARCANUS_STAFF.get())).input(Ingredient.of(ModItems.DRAGON_SCALE.get()), 1).input(Ingredient.of(ModItems.OBSIDIANSTEEL_INGOT.get()), 1).requirements(dracoArcanusHelmet));
        this.register(DRACO_ARCANUS_PICKAXE, new TransmuteInputResult(context.lookup(Registries.ITEM).getOrThrow(ModItems.DRACO_ARCANUS_PICKAXE.getKey())), Items.NETHERITE_PICKAXE, builder -> builder.input(Ingredient.of(ModItems.DRACO_ARCANUS_STAFF.get())).input(Ingredient.of(ModItems.DRAGON_SCALE.get()), 3).input(Ingredient.of(ModItems.OBSIDIANSTEEL_INGOT.get()), 3).requirements(dracoArcanusHelmet));
        this.register(DRACO_ARCANUS_AXE, new TransmuteInputResult(context.lookup(Registries.ITEM).getOrThrow(ModItems.DRACO_ARCANUS_AXE.getKey())), Items.NETHERITE_AXE, builder -> builder.input(Ingredient.of(ModItems.DRACO_ARCANUS_STAFF.get())).input(Ingredient.of(ModItems.DRAGON_SCALE.get()), 3).input(Ingredient.of(ModItems.OBSIDIANSTEEL_INGOT.get()), 3).requirements(dracoArcanusHelmet));
        this.register(DRACO_ARCANUS_HOE, new TransmuteInputResult(context.lookup(Registries.ITEM).getOrThrow(ModItems.DRACO_ARCANUS_HOE.getKey())), Items.NETHERITE_HOE, builder -> builder.input(Ingredient.of(ModItems.DRACO_ARCANUS_STAFF.get())).input(Ingredient.of(ModItems.DRAGON_SCALE.get()), 2).input(Ingredient.of(ModItems.OBSIDIANSTEEL_INGOT.get()), 2).requirements(dracoArcanusHelmet));
        this.register(DEORUM_SWORD, ModItems.DEORUM_SWORD.get(), Items.GOLDEN_SWORD, builder -> builder.input(Ingredient.of(ModItems.STELLARITE_PIECE.get())).input(Ingredient.of(ModItems.DEORUM_INGOT.get()), 2).input(Ingredient.of(ModItems.EDELWOOD_STICK.get()), 1).requirements(arcaneGoldenTool));
        this.register(DEORUM_SHOVEL, ModItems.DEORUM_SHOVEL.get(), Items.GOLDEN_SHOVEL, builder -> builder.input(Ingredient.of(ModItems.STELLARITE_PIECE.get())).input(Ingredient.of(ModItems.DEORUM_INGOT.get()), 1).input(Ingredient.of(ModItems.EDELWOOD_STICK.get()), 2).requirements(arcaneGoldenTool));
        this.register(DEORUM_PICKAXE, ModItems.DEORUM_PICKAXE.get(), Items.GOLDEN_PICKAXE, builder -> builder.input(Ingredient.of(ModItems.STELLARITE_PIECE.get())).input(Ingredient.of(ModItems.DEORUM_INGOT.get()), 3).input(Ingredient.of(ModItems.EDELWOOD_STICK.get()), 2).requirements(arcaneGoldenTool));
        this.register(DEORUM_AXE, ModItems.DEORUM_AXE.get(), Items.GOLDEN_AXE, builder -> builder.input(Ingredient.of(ModItems.STELLARITE_PIECE.get())).input(Ingredient.of(ModItems.DEORUM_INGOT.get()), 3).input(Ingredient.of(ModItems.EDELWOOD_STICK.get()), 2).requirements(arcaneGoldenTool));
        this.register(DEORUM_HOE, ModItems.DEORUM_HOE.get(), Items.GOLDEN_HOE, builder -> builder.input(Ingredient.of(ModItems.STELLARITE_PIECE.get())).input(Ingredient.of(ModItems.DEORUM_INGOT.get()), 2).input(Ingredient.of(ModItems.EDELWOOD_STICK.get()), 2).requirements(arcaneGoldenTool));
        this.register(DEORUM_BLACKSMITH_GAVEL, ModItems.DEORUM_BLACKSMITH_GAVEL.get(), ModItems.GOLDEN_BLACKSMITH_GAVEL.get(), builder -> builder.input(Ingredient.of(ModItems.STELLARITE_PIECE.get())).input(Ingredient.of(ModItems.DEORUM_INGOT.get()), 4).input(Ingredient.of(ModItems.EDELWOOD_STICK.get()), 2).input(Ingredient.of(ModItems.BLACKSMITH_GAVEL_HEAD.get())).requirements(arcaneGoldenTool));

        this.register(DRACO_ARCANUS_SCEPTER, ModItems.DRACO_ARCANUS_SCEPTER.get(), ModItems.DARK_NETHER_STAR.get(), builder -> builder.input(Ingredient.of(ModItems.DRACO_ARCANUS_STAFF.get())).input(Ingredient.of(Items.DIAMOND), 2).input(Ingredient.of(ModItems.OBSIDIANSTEEL_INGOT.get())).input(Ingredient.of(ModItems.DRAGON_SCALE.get()), 2).requirements(dracoArcanusChestplate));
        this.register(DRACO_ARCANUS_CHESTPLATE, new TransmuteInputResult(context.lookup(Registries.ITEM).getOrThrow(ModItems.DRACO_ARCANUS_CHESTPLATE.getKey())), Items.NETHERITE_CHESTPLATE, builder -> builder.input(Ingredient.of(ModItems.DRAGON_SCALE.get()), 4).input(Ingredient.of(ModItems.OBSIDIANSTEEL_INGOT.get()), 3).requirements(dracoArcanusChestplate));
        this.register(DRACO_ARCANUS_LEGGINGS, new TransmuteInputResult(context.lookup(Registries.ITEM).getOrThrow(ModItems.DRACO_ARCANUS_LEGGINGS.getKey())), Items.NETHERITE_LEGGINGS, builder -> builder.input(Ingredient.of(ModItems.DRAGON_SCALE.get()), 3).input(Ingredient.of(ModItems.OBSIDIANSTEEL_INGOT.get()), 3).requirements(dracoArcanusLeggings));
        this.register(DRACO_ARCANUS_BOOTS, new TransmuteInputResult(context.lookup(Registries.ITEM).getOrThrow(ModItems.DRACO_ARCANUS_BOOTS.getKey())), Items.NETHERITE_BOOTS, builder -> builder.input(Ingredient.of(ModItems.DRAGON_SCALE.get()), 2).input(Ingredient.of(ModItems.OBSIDIANSTEEL_INGOT.get()), 2).requirements(dracoArcanusBoots));

        this.register(TYR_HELMET, new TransmuteInputResult(context.lookup(Registries.ITEM).getOrThrow(ModItems.TYR_HELMET.getKey())), ModItems.DRACO_ARCANUS_HELMET, builder -> builder.input(Ingredient.of(ModItems.SEA_PRISM.get())).input(Ingredient.of(ModItems.AQUATIC_DRAGON_SCALE.get()), 4).input(Ingredient.of(ModItems.GOLDEN_DRAGON_SCALE.get()), 1).requirements(tyrHelmet));
        this.register(TYR_CHESTPLATE, new TransmuteInputResult(context.lookup(Registries.ITEM).getOrThrow(ModItems.TYR_CHESTPLATE.getKey())), ModItems.DRACO_ARCANUS_CHESTPLATE, builder -> builder.input(Ingredient.of(ModItems.SMELTER_PRISM.get())).input(Ingredient.of(ModItems.AQUATIC_DRAGON_SCALE.get()), 4).input(Ingredient.of(ModItems.GOLDEN_DRAGON_SCALE.get()), 3).requirements(tyrChestplate));
        this.register(TYR_LEGGINGS, new TransmuteInputResult(context.lookup(Registries.ITEM).getOrThrow(ModItems.TYR_LEGGINGS.getKey())), ModItems.DRACO_ARCANUS_LEGGINGS, builder -> builder.input(Ingredient.of(ModItems.TERRASTOMP_PRISM.get())).input(Ingredient.of(ModItems.AQUATIC_DRAGON_SCALE.get()), 4).input(Ingredient.of(ModItems.GOLDEN_DRAGON_SCALE.get()), 3).requirements(tyrLeggings));
        this.register(TYR_BOOTS, new TransmuteInputResult(context.lookup(Registries.ITEM).getOrThrow(ModItems.TYR_BOOTS.getKey())), ModItems.DRACO_ARCANUS_BOOTS, builder -> builder.input(Ingredient.of(ModItems.WHIRLWIND_PRISM.get())).input(Ingredient.of(ModItems.AQUATIC_DRAGON_SCALE.get()), 3).input(Ingredient.of(ModItems.GOLDEN_DRAGON_SCALE.get()), 2).requirements(tyrBoots));

        this.register(UPGRADE_TIER_2, new UpgradeTierResult(2), new ItemStack(ModBlocks.EDELWOOD_PLANKS.get()), builder -> builder.input(Ingredient.of(ModItems.ARCANE_CRYSTAL.get()), 4).input(Ingredient.of(ModItems.SPAWNER_SCRAP.get()), 4).requirements(tier2).magicCircle(ModMagicCircles.UPGRADE_TIER));
        this.register(UPGRADE_TIER_3, new UpgradeTierResult(3), new ItemStack(ModBlocks.CHISELED_POLISHED_DARKSTONE.get()), builder -> builder.input(Ingredient.of(ModItems.ARCANE_CRYSTAL.get()), 4).input(Ingredient.of(ModItems.DEORUM_INGOT.get()), 4).requirements(tier3).magicCircle(ModMagicCircles.UPGRADE_TIER));
        this.register(UPGRADE_TIER_4, new UpgradeTierResult(4), new ItemStack(ModBlocks.CHISELED_POLISHED_DARKSTONE.get()), builder -> builder.input(Ingredient.of(ModItems.STELLARITE_PIECE.get()), 4).input(Ingredient.of(ModItems.RUNE.get()), 4).requirements(tier4).magicCircle(ModMagicCircles.UPGRADE_TIER));
        this.register(UPGRADE_TIER_5, new UpgradeTierResult(5), new ItemStack(ModBlocks.STELLARITE_BLOCK.get()), builder -> builder.input(Ingredient.of(Blocks.SCULK_CATALYST), 4).input(Ingredient.of(ModItems.DARK_NETHER_STAR.get()), 2).input(Ingredient.of(ModItems.DRAGON_SCALE.get()), 2).requirements(tier5).magicCircle(ModMagicCircles.UPGRADE_FINAL_TIER));
    }

    private RitualRequirements requirements(EssencesDefinition essences, UnaryOperator<RitualRequirements.Builder> builder) {
        return builder.apply(RitualRequirements.builder(essences)).build();
    }

    private void register(ResourceKey<Ritual> key, ItemLike result, ItemLike mainIngredient, UnaryOperator<RitualBuilder> builder) {
        this.getContext().register(key, builder.apply(new RitualBuilder(new ItemStack(mainIngredient), new CreateItemResult(new ItemStack(result)), this.magicCircleLookup)).build());
    }

    private void register(ResourceKey<Ritual> key, ItemStack result, ItemStack mainIngredient, UnaryOperator<RitualBuilder> builder) {
        this.getContext().register(key, builder.apply(new RitualBuilder(mainIngredient, new CreateItemResult(result), this.magicCircleLookup)).build());
    }

    private void register(ResourceKey<Ritual> key, RitualResult result, ItemLike mainIngredient, UnaryOperator<RitualBuilder> builder) {
        this.getContext().register(key, builder.apply(new RitualBuilder(new ItemStack(mainIngredient), result, this.magicCircleLookup)).build());
    }

    private void register(ResourceKey<Ritual> key, RitualResult result, ItemStack mainIngredient, UnaryOperator<RitualBuilder> builder) {
        this.getContext().register(key, builder.apply(new RitualBuilder(mainIngredient, result, this.magicCircleLookup)).build());
    }
}
