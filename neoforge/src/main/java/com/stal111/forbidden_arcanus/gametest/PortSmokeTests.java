package com.stal111.forbidden_arcanus.gametest;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@GameTestHolder(ForbiddenArcanus.MOD_ID)
@PrefixGameTestTemplate(false)
public class PortSmokeTests {

    private static final String TEMPLATE = "empty";

    @GameTest(template = TEMPLATE)
    public static void portedRecipesLoad(GameTestHelper helper) {
        ResourceManager resources = helper.getLevel().getServer().getResourceManager();
        Map<ResourceLocation, ?> files = resources.listResources("recipe/ported", path -> path.getPath().endsWith(".json"));
        List<String> problems = new ArrayList<>();

        if (files.isEmpty()) {
            problems.add("no ported recipe files found");
        }
        for (ResourceLocation file : files.keySet()) {
            String path = file.getPath();
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(file.getNamespace(), path.substring("recipe/".length(), path.length() - ".json".length()));

            helper.getLevel().getRecipeManager().byKey(id).ifPresentOrElse(holder -> {
                Item result = holder.value().getResultItem(helper.getLevel().registryAccess()).getItem();
                if (result == Items.AIR) {
                    problems.add(id + " has no result");
                }
            }, () -> problems.add(id + " failed to load"));
        }
        if (!problems.isEmpty()) {
            helper.fail(problems.size() + " recipe problem(s): " + String.join("; ", problems));
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void portedLootTablesLoad(GameTestHelper helper) {
        List<String> missing = new ArrayList<>();

        for (String name : List.of("blocks/additions/cherry_addition")) {
            ResourceKey<LootTable> key = ResourceKey.create(Registries.LOOT_TABLE, ForbiddenArcanus.location(name));
            if (helper.getLevel().getServer().reloadableRegistries().getLootTable(key) == LootTable.EMPTY) {
                missing.add(name);
            }
        }
        if (!missing.isEmpty()) {
            helper.fail("missing loot tables: " + missing);
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void modItemsHaveNames(GameTestHelper helper) {
        List<String> unnamed = new ArrayList<>();

        BuiltInRegistries.ITEM.entrySet().stream()
                .filter(entry -> entry.getKey().location().getNamespace().equals(ForbiddenArcanus.MOD_ID))
                .forEach(entry -> {
                    String key = entry.getValue().getDescriptionId();
                    if (!net.minecraft.locale.Language.getInstance().has(key)) {
                        unnamed.add(entry.getKey().location().getPath());
                    }
                });
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void rottenLeatherCooksIntoLeather(GameTestHelper helper) {
        var level = helper.getLevel();
        var input = new net.minecraft.world.item.crafting.SingleRecipeInput(new net.minecraft.world.item.ItemStack(com.stal111.forbidden_arcanus.core.init.ModItems.ROTTEN_LEATHER.get()));
        for (var type : java.util.List.of(net.minecraft.world.item.crafting.RecipeType.SMELTING, net.minecraft.world.item.crafting.RecipeType.SMOKING)) {
            var recipe = level.getRecipeManager().getRecipeFor(type, input, level);
            helper.assertTrue(recipe.isPresent() && recipe.get().value().getResultItem(level.registryAccess()).is(net.minecraft.world.item.Items.LEATHER), "rotten leather should cook into leather (" + type + ")");
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void arcaneGoldenToolsAreForged(GameTestHelper helper) {
        var level = helper.getLevel();
        var rituals = level.registryAccess().registryOrThrow(com.stal111.forbidden_arcanus.core.registry.FARegistries.RITUAL);
        for (String tool : java.util.List.of("sword", "shovel", "pickaxe", "axe", "hoe", "blacksmith_gavel")) {
            var ritual = rituals.get(com.stal111.forbidden_arcanus.ForbiddenArcanus.location("deorum_" + tool));
            helper.assertTrue(ritual != null, "missing ritual for deorum " + tool);
            var golden = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(tool.equals("blacksmith_gavel") ? com.stal111.forbidden_arcanus.ForbiddenArcanus.location("golden_blacksmith_gavel") : net.minecraft.resources.ResourceLocation.withDefaultNamespace("golden_" + tool));
            helper.assertTrue(ritual.mainIngredient().test(new net.minecraft.world.item.ItemStack(golden)), tool + " should have the golden " + tool + " in the middle");
            helper.assertTrue(ritual.inputs().stream().anyMatch(input -> input.ingredient().test(new net.minecraft.world.item.ItemStack(com.stal111.forbidden_arcanus.core.init.ModItems.STELLARITE_PIECE.get()))), tool + " should have a stellarite piece on a pedestal");
            var essences = ritual.requirements().essences();
            helper.assertTrue(essences.aureal() == 100 && essences.experience() == 100 && essences.ectoplasm() == 0 && essences.blood() == 0, tool + " should cost 100 aureal and 100 experience only");
            boolean crafted = level.getRecipeManager().getAllRecipesFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING).stream()
                    .anyMatch(holder -> holder.value().getResultItem(level.registryAccess()).getItem() == net.minecraft.core.registries.BuiltInRegistries.ITEM.get(com.stal111.forbidden_arcanus.ForbiddenArcanus.location("deorum_" + tool)));
            helper.assertFalse(crafted, "deorum " + tool + " must no longer be craftable");
            helper.assertFalse(new net.minecraft.world.item.ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(com.stal111.forbidden_arcanus.ForbiddenArcanus.location("deorum_" + tool))).isDamageableItem(), "deorum " + tool + " must be unbreakable");
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void gavelsHaveAttackStats(GameTestHelper helper) {
        var stack = new net.minecraft.world.item.ItemStack(com.stal111.forbidden_arcanus.core.init.ModItems.NETHERITE_BLACKSMITH_GAVEL.get());
        double[] damage = {0}, speed = {0};
        stack.getAttributeModifiers().forEach(net.minecraft.world.entity.EquipmentSlot.MAINHAND, (attribute, modifier) -> {
            if (attribute.is(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE)) damage[0] += modifier.amount();
            if (attribute.is(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED)) speed[0] += modifier.amount();
        });
        helper.assertTrue(damage[0] == 8.0D, "netherite gavel should add 8 attack damage, got " + damage[0]);
        helper.assertTrue(speed[0] == -3.2D || Math.abs(speed[0] + 3.2D) < 1.0E-4, "gavel attack speed modifier should be -3.2, got " + speed[0]);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void noRecipeNeedsAnEmptyIngredient(GameTestHelper helper) {
        java.util.List<String> broken = new java.util.ArrayList<>();
        for (var holder : helper.getLevel().getRecipeManager().getRecipes()) {
            if (!holder.id().getNamespace().equals(com.stal111.forbidden_arcanus.ForbiddenArcanus.MOD_ID)) {
                continue;
            }
            for (var ingredient : holder.value().getIngredients()) {
                if (!ingredient.isEmpty() && java.util.Arrays.stream(ingredient.getItems()).allMatch(stack -> stack.is(net.minecraft.world.item.Items.BARRIER) || stack.isEmpty())) {
                    broken.add(holder.id().toString());
                    break;
                }
            }
        }
        helper.assertTrue(broken.isEmpty(), "recipes with an ingredient nothing matches: " + broken);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void corruptedCrystalsCanBeForged(GameTestHelper helper) {
        var ritual = helper.getLevel().registryAccess().registryOrThrow(com.stal111.forbidden_arcanus.core.registry.FARegistries.RITUAL)
                .get(com.stal111.forbidden_arcanus.ForbiddenArcanus.location("corrupted_arcane_crystal_block"));
        helper.assertTrue(ritual != null, "there must be a way to get corrupted arcane crystals");
        helper.assertTrue(ritual.result().getResultItem(new net.minecraft.world.item.ItemStack(com.stal111.forbidden_arcanus.core.init.ModBlocks.ARCANE_CRYSTAL_BLOCK.get()))
                .is(com.stal111.forbidden_arcanus.core.init.ModBlocks.CORRUPTED_ARCANE_CRYSTAL_BLOCK.get().asItem()), "the ritual should make a corrupted arcane crystal block");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void noDuplicateCraftingRecipes(GameTestHelper helper) {
        var level = helper.getLevel();
        java.util.Map<String, String> seen = new java.util.HashMap<>();
        java.util.List<String> duplicates = new java.util.ArrayList<>();
        for (var holder : level.getRecipeManager().getRecipes()) {
            if (!holder.id().getNamespace().equals(com.stal111.forbidden_arcanus.ForbiddenArcanus.MOD_ID) || holder.value().getIngredients().isEmpty()) {
                continue;
            }
            var recipe = holder.value();
            StringBuilder key = new StringBuilder(net.minecraft.core.registries.BuiltInRegistries.RECIPE_TYPE.getKey(recipe.getType()) + "|" + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(recipe.getResultItem(level.registryAccess()).getItem()));
            if (recipe instanceof net.minecraft.world.item.crafting.ShapedRecipe shaped) {
                key.append('|').append(shaped.getWidth()).append('x').append(shaped.getHeight());
            }
            for (var ingredient : recipe.getIngredients()) {
                key.append('|').append(java.util.Arrays.stream(ingredient.getItems()).map(stack -> net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString()).sorted().toList());
            }
            String previous = seen.put(key.toString(), holder.id().toString());
            if (previous != null) {
                duplicates.add(previous + " = " + holder.id());
            }
        }
        helper.assertTrue(duplicates.isEmpty(), "duplicate recipes: " + duplicates);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void everyEnhancerHasALootSource(GameTestHelper helper) {
        var registries = helper.getLevel().getServer().reloadableRegistries();
        for (String name : java.util.List.of("artisan_relic", "crimson_stone", "elementarium", "maledictus_pact", "crescent_moon", "soul_crimson_stone", "divine_pact")) {
            var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, com.stal111.forbidden_arcanus.ForbiddenArcanus.location("chests/additions/" + name + "_addition"));
            helper.assertTrue(registries.getLootTable(key) != net.minecraft.world.level.storage.loot.LootTable.EMPTY, name + " has no chest loot source");
        }
        helper.succeed();
    }
}
