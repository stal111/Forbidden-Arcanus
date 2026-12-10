package com.stal111.forbidden_arcanus.datagen.recipes

import com.stal111.forbidden_arcanus.common.item.crafting.CombineAurealTankRecipe
import net.minecraft.advancements.Advancement
import net.minecraft.core.HolderLookup
import net.minecraft.data.recipes.RecipeOutput
import net.minecraft.data.recipes.SpecialRecipeBuilder
import net.minecraft.data.worldgen.BootstrapContext
import net.minecraft.world.item.crafting.Recipe
import net.valhelsia.dataforge.recipe.RecipeSubProvider

class SpecialRecipesProvider(
    recipeOutput: BootstrapContext<Recipe<*>>,
    advancementOutput: BootstrapContext<Advancement>
) : RecipeSubProvider(recipeOutput, advancementOutput) {
    override fun buildRecipes() {
        SpecialRecipeBuilder.special { CombineAurealTankRecipe() }.save(output, "combine_aureal_tank")
    }
}
