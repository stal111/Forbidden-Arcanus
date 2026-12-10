package com.stal111.forbidden_arcanus.datagen.recipes

import com.stal111.forbidden_arcanus.ForbiddenArcanus
import com.stal111.forbidden_arcanus.core.init.ModItems
import net.minecraft.advancements.Advancement
import net.minecraft.core.registries.Registries
import net.minecraft.data.worldgen.BootstrapContext
import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.ItemStackTemplate
import net.minecraft.world.item.crafting.BrewingRecipe
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.PotionIngredient
import net.minecraft.world.item.crafting.Recipe
import net.neoforged.neoforge.common.Tags
import net.valhelsia.dataforge.recipe.RecipeSubProvider
import java.util.Optional

class BrewingRecipeProvider(
    recipeOutput: BootstrapContext<Recipe<*>>,
    advancementOutput: BootstrapContext<Advancement>
) : RecipeSubProvider(recipeOutput, advancementOutput) {
    override fun buildRecipes() {
        val recipeKey = ResourceKey.create(
            Registries.RECIPE,
            ForbiddenArcanus.identifier("brewing/splash_aureal_bottle"),
        )
        val recipe = BrewingRecipe(
            PotionIngredient.of(ModItems.AUREAL_BOTTLE.get()),
            PotionIngredient(Ingredient.of(items.getOrThrow(Tags.Items.GUNPOWDERS)), Optional.empty()),
            ItemStackTemplate(ModItems.SPLASH_AUREAL_BOTTLE.get()),
        )

        output.accept(recipeKey, recipe, null)
    }
}