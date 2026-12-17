package com.stal111.forbidden_arcanus.data.recipes;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.ClibanoCookingTimes;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MoltenMaterial;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MoltenMaterialType;
import com.stal111.forbidden_arcanus.common.item.crafting.ClibanoAlloyingRecipe;
import com.stal111.forbidden_arcanus.common.item.crafting.ClibanoMeltingRecipe;
import com.stal111.forbidden_arcanus.core.init.ModBlocks;
import com.stal111.forbidden_arcanus.core.init.ModItems;
import com.stal111.forbidden_arcanus.core.registry.FARegistries;
import com.stal111.forbidden_arcanus.data.clibano.ModMoltenMaterialTypes;
import com.stal111.forbidden_arcanus.util.ModTags;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.Tags;
import net.valhelsia.valhelsia_core.datagen.recipes.RecipeSubProvider;
import net.valhelsia.valhelsia_core.datagen.recipes.ValhelsiaRecipeProvider;

import java.util.List;

public class ClibanoRecipeProvider extends RecipeSubProvider {

    private final ValhelsiaRecipeProvider provider;
    private HolderGetter<MoltenMaterialType> materials;

    public ClibanoRecipeProvider(ValhelsiaRecipeProvider provider) {
        super(provider);
        this.provider = provider;
    }

    @Override
    protected void registerRecipes(HolderLookup.Provider lookupProvider) {
        this.materials = lookupProvider.lookupOrThrow(FARegistries.MOLTEN_MATERIAL_TYPE);

        this.melting("arcane_crystal", Ingredient.of(ModItems.ARCANE_CRYSTAL.get()), ModMoltenMaterialTypes.ARCANE_CRYSTAL, 100);
        this.melting("asterite", Ingredient.of(ModItems.ASTERITE_CHUNK.get()), ModMoltenMaterialTypes.ASTERITE, 500);
        this.melting("coal", Ingredient.of(ItemTags.COAL_ORES), ModMoltenMaterialTypes.COAL, 100);
        this.melting("copper", Ingredient.of(ItemTags.COPPER_ORES), ModMoltenMaterialTypes.COPPER, 100);
        this.melting("copper_from_melting_raw_copper", Ingredient.of(Tags.Items.RAW_MATERIALS_COPPER), ModMoltenMaterialTypes.COPPER, 100);
        this.melting("diamond", Ingredient.of(ItemTags.DIAMOND_ORES), ModMoltenMaterialTypes.DIAMOND, 100);
        this.melting("emerald", Ingredient.of(ItemTags.EMERALD_ORES), ModMoltenMaterialTypes.EMERALD, 100);
        this.melting("gold", Ingredient.of(ItemTags.GOLD_ORES), ModMoltenMaterialTypes.GOLD, 100);
        this.melting("gold_from_melting_raw_gold", Ingredient.of(Tags.Items.RAW_MATERIALS_GOLD), ModMoltenMaterialTypes.GOLD, 100);
        this.melting("iron", Ingredient.of(ItemTags.IRON_ORES), ModMoltenMaterialTypes.IRON, 100);
        this.melting("iron_from_melting_raw_iron", Ingredient.of(Tags.Items.RAW_MATERIALS_IRON), ModMoltenMaterialTypes.IRON, 100);
        this.melting("lapis_lazuli", Ingredient.of(ItemTags.LAPIS_ORES), ModMoltenMaterialTypes.LAPIS_LAZULI, 100);
        this.melting("netherite", Ingredient.of(Items.ANCIENT_DEBRIS), ModMoltenMaterialTypes.NETHERITE, 100);
        this.melting("obsidian", Ingredient.of(Items.OBSIDIAN), ModMoltenMaterialTypes.OBSIDIAN, 200);
        this.melting("rune", Ingredient.of(ModTags.Items.RUNIC_STONES), ModMoltenMaterialTypes.RUNE, 100);

        this.alloying("deorum_ingot", ModItems.DEORUM_INGOT.get(), 100, this.material(ModMoltenMaterialTypes.GOLD, 18), this.material(ModMoltenMaterialTypes.ARCANE_CRYSTAL, 36));
        this.alloying("netherite_ingot", Items.NETHERITE_INGOT, 100, this.material(ModMoltenMaterialTypes.NETHERITE, 27), this.material(ModMoltenMaterialTypes.GOLD, 27));
        this.alloying("obsidiansteel_ingot", ModItems.OBSIDIANSTEEL_INGOT.get(), 100, this.material(ModMoltenMaterialTypes.IRON, 9), this.material(ModMoltenMaterialTypes.OBSIDIAN, 9));
        this.alloying("stygian_steel_ingot", ModItems.STYGIAN_STEEL_INGOT.get(), 100, this.material(ModMoltenMaterialTypes.COPPER, 36), this.material(ModMoltenMaterialTypes.IRON, 18), this.material(ModMoltenMaterialTypes.GOLD, 18), this.material(ModMoltenMaterialTypes.ASTERITE, 36));
        this.transform("yellow_orchid", Ingredient.of(Items.BLUE_ORCHID), com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssenceType.AUREAL, 65, ModBlocks.YELLOW_ORCHID.get());
        this.transform("aurum_sapling", Ingredient.of(ModTags.Items.AURUM_SAPLING_INGREDIENT), com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssenceType.AUREAL, 58, ModBlocks.AURUM_SAPLING.get());
        this.transform("fungyss", Ingredient.of(ModTags.Items.FUNGYSS_INGREDIENT), com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssenceType.AUREAL, 84, ModBlocks.FUNGYSS.get());
        this.transform("growing_edelwood", Ingredient.of(ModTags.Items.GROWING_EDELWOOD_INGREDIENT), com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssenceType.ECTOPLASM, 76, ModBlocks.GROWING_EDELWOOD.get());
    }

    private void transform(String name, Ingredient input, com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssenceType type, int amount, ItemLike result) {
        com.stal111.forbidden_arcanus.common.item.crafting.EssenceTransformRecipe recipe = new com.stal111.forbidden_arcanus.common.item.crafting.EssenceTransformRecipe(input, com.stal111.forbidden_arcanus.common.essence.EssenceValue.of(type, amount), new ItemStack(result));
        this.provider.getRecipeOutput().accept(ForbiddenArcanus.location("essence_transform/" + name), recipe, null);
    }

    private MoltenMaterial material(ResourceKey<MoltenMaterialType> type, int amount) {
        return new MoltenMaterial(this.materials.getOrThrow(type), amount);
    }

    private void melting(String name, Ingredient ingredient, ResourceKey<MoltenMaterialType> type, int cookingTime) {
        ClibanoMeltingRecipe recipe = new ClibanoMeltingRecipe(ingredient, this.material(type, 9), ClibanoCookingTimes.of(cookingTime));
        this.provider.getRecipeOutput().accept(ForbiddenArcanus.location("clibano/melting/" + name), recipe, null);
    }

    private void alloying(String name, ItemLike result, int duration, MoltenMaterial... required) {
        ClibanoAlloyingRecipe recipe = new ClibanoAlloyingRecipe(List.of(required), new ItemStack(result), duration);
        this.provider.getRecipeOutput().accept(ForbiddenArcanus.location("clibano/alloying/" + name), recipe, null);
    }
}
