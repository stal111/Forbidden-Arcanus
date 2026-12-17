package com.stal111.forbidden_arcanus.core.init;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.common.item.crafting.ApplyModifierRecipe;
import com.stal111.forbidden_arcanus.common.item.crafting.CombineAurealTankRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.valhelsia.valhelsia_core.api.common.registry.RegistryClass;
import net.valhelsia.valhelsia_core.api.common.registry.RegistryEntry;
import net.valhelsia.valhelsia_core.api.common.registry.helper.MappedRegistryHelper;

/**
 * @author stal111
 * @since 2023-08-11
 */
public class ModRecipeSerializers implements RegistryClass {

    public static final MappedRegistryHelper<RecipeSerializer<?>> HELPER = ForbiddenArcanus.REGISTRY_MANAGER.getHelper(Registries.RECIPE_SERIALIZER);

    public static final RegistryEntry<RecipeSerializer<?>, RecipeSerializer<ApplyModifierRecipe>> APPLY_MODIFIER = HELPER.register("apply_modifier", ApplyModifierRecipe.Serializer::new);
    public static final RegistryEntry<RecipeSerializer<?>, RecipeSerializer<com.stal111.forbidden_arcanus.common.item.crafting.ClibanoMeltingRecipe>> CLIBANO_MELTING = HELPER.register("clibano_melting", com.stal111.forbidden_arcanus.common.item.crafting.ClibanoMeltingRecipe.Serializer::new);
    public static final RegistryEntry<RecipeSerializer<?>, RecipeSerializer<com.stal111.forbidden_arcanus.common.item.crafting.ClibanoAlloyingRecipe>> CLIBANO_ALLOYING = HELPER.register("clibano_alloying", com.stal111.forbidden_arcanus.common.item.crafting.ClibanoAlloyingRecipe.Serializer::new);
    public static final RegistryEntry<RecipeSerializer<?>, RecipeSerializer<com.stal111.forbidden_arcanus.common.item.crafting.EssenceTransformRecipe>> ESSENCE_TRANSFORM = HELPER.register("essence_transform", com.stal111.forbidden_arcanus.common.item.crafting.EssenceTransformRecipe.Serializer::new);
    public static final RegistryEntry<RecipeSerializer<?>, RecipeSerializer<CombineAurealTankRecipe>> COMBINE_AUREAL_TANK = HELPER.register("combine_aureal_tank", () -> new SimpleCraftingRecipeSerializer<>(CombineAurealTankRecipe::new));

}
