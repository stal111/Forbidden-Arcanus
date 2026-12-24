package com.stal111.forbidden_arcanus.common.item.crafting;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.ClibanoCookingTimes;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.ClibanoFireType;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MoltenMaterial;
import com.stal111.forbidden_arcanus.common.item.crafting.display.ClibanoRecipeDisplay;
import com.stal111.forbidden_arcanus.common.item.crafting.input.ClibanoMeltingRecipeInput;
import com.stal111.forbidden_arcanus.common.item.enhancer.EnhancerRequirement;
import com.stal111.forbidden_arcanus.core.init.ModBlocks;
import com.stal111.forbidden_arcanus.core.init.ModRecipeTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.List;

public class ClibanoMeltingRecipe implements Recipe<ClibanoMeltingRecipeInput> {

    private static final MapCodec<ClibanoMeltingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC.fieldOf("ingredient").forGetter(recipe -> recipe.ingredient),
            MoltenMaterial.CODEC.fieldOf("result").forGetter(recipe -> recipe.result),
            ClibanoCookingTimes.CODEC.optionalFieldOf("cooking_time", ClibanoMeltingRecipe.DEFAULT_COOKING_TIMES).forGetter(recipe -> recipe.cookingTimes),
            EnhancerRequirement.CODEC.optionalFieldOf("enhancers", EnhancerRequirement.NONE).forGetter(recipe -> recipe.enhancers)
    ).apply(instance, ClibanoMeltingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClibanoMeltingRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC,
            ClibanoMeltingRecipe::ingredient,
            MoltenMaterial.STREAM_CODEC,
            ClibanoMeltingRecipe::result,
            ClibanoCookingTimes.STREAM_CODEC,
            recipe -> recipe.cookingTimes,
            EnhancerRequirement.STREAM_CODEC,
            ClibanoMeltingRecipe::enhancers,
            ClibanoMeltingRecipe::new
    );

    public static final RecipeSerializer<ClibanoMeltingRecipe> SERIALIZER = new RecipeSerializer<>(CODEC, STREAM_CODEC);

    private final Ingredient ingredient;
    private final MoltenMaterial result;
    private final ClibanoCookingTimes cookingTimes;
    private final EnhancerRequirement enhancers;

    private @Nullable PlacementInfo placementInfo;

    public ClibanoMeltingRecipe(
            Ingredient ingredient,
            MoltenMaterial result,
            ClibanoCookingTimes cookingTimes,
            EnhancerRequirement enhancers) {
        this.ingredient = ingredient;
        this.result = result;
        this.cookingTimes = cookingTimes;
        this.enhancers = enhancers;
    }

    public static final ClibanoCookingTimes DEFAULT_COOKING_TIMES = ClibanoCookingTimes.of(100);

    public Ingredient ingredient() {
        return this.ingredient;
    }

    public EnhancerRequirement enhancers() {
        return this.enhancers;
    }

    @Override
    public boolean matches(@NotNull ClibanoMeltingRecipeInput input, @NotNull Level level) {
        if (!this.enhancers.matches(input.enhancers())) {
            return false;
        }
        return this.ingredient.test(input.item());
    }

    @Override
    public ItemStack assemble(ClibanoMeltingRecipeInput input) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public String group() {
        return "";
    }

    public int getCookingTime(ClibanoFireType fireType) {
        return this.cookingTimes.get(fireType);
    }

    public MoltenMaterial result() {
        return this.result;
    }

    @Override
    public @NotNull RecipeSerializer<? extends Recipe<ClibanoMeltingRecipeInput>> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public @NotNull RecipeType<? extends Recipe<ClibanoMeltingRecipeInput>> getType() {
        return ModRecipeTypes.CLIBANO_MELTING.get();
    }

    @Override
    public PlacementInfo placementInfo() {
        if (this.placementInfo == null) {
            this.placementInfo = PlacementInfo.create(this.ingredient);
        }

        return this.placementInfo;
    }

    @Override
    public List<RecipeDisplay> display() {
        return List.of(
                new ClibanoRecipeDisplay(
                        this.ingredient.display(),
                        SlotDisplay.AnyFuel.INSTANCE,
                        this.result,
                        new SlotDisplay.ItemSlotDisplay(ModBlocks.CLIBANO_CORE.get().asItem()),
                        this.cookingTimes.get(ClibanoFireType.FIRE)
                )
        );
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.FURNACE_MISC;
    }
}
