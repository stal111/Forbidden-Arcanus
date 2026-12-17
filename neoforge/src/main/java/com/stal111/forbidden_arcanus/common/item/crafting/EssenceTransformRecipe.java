package com.stal111.forbidden_arcanus.common.item.crafting;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.stal111.forbidden_arcanus.common.essence.EssenceValue;
import com.stal111.forbidden_arcanus.common.item.crafting.input.EssenceTransformInput;
import com.stal111.forbidden_arcanus.core.init.ModRecipeSerializers;
import com.stal111.forbidden_arcanus.core.init.ModRecipeTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public record EssenceTransformRecipe(Ingredient input, EssenceValue essence, ItemStack result) implements Recipe<EssenceTransformInput> {

    public static final MapCodec<EssenceTransformRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("input").forGetter(EssenceTransformRecipe::input),
            EssenceValue.CODEC.fieldOf("essence").forGetter(EssenceTransformRecipe::essence),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(EssenceTransformRecipe::result)
    ).apply(instance, EssenceTransformRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, EssenceTransformRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, EssenceTransformRecipe::input,
            EssenceValue.STREAM_CODEC.cast(), EssenceTransformRecipe::essence,
            ItemStack.STREAM_CODEC, EssenceTransformRecipe::result,
            EssenceTransformRecipe::new
    );

    @Override
    public boolean matches(@NotNull EssenceTransformInput input, @NotNull Level level) {
        return this.input.test(input.item()) && input.essenceValue().type() == this.essence.type() && input.essenceValue().amount() >= this.essence.amount();
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull EssenceTransformInput input, HolderLookup.@NotNull Provider registries) {
        return this.result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public @NotNull ItemStack getResultItem(HolderLookup.@NotNull Provider registries) {
        return this.result;
    }

    @Override
    public @NotNull NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, this.input);
    }

    @Override
    public @NotNull ItemStack getToastSymbol() {
        return new ItemStack(Items.CAULDRON);
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() {
        return ModRecipeSerializers.ESSENCE_TRANSFORM.get();
    }

    @Override
    public @NotNull RecipeType<?> getType() {
        return ModRecipeTypes.ESSENCE_TRANSFORM.get();
    }

    public static class Serializer implements RecipeSerializer<EssenceTransformRecipe> {

        @Override
        public @NotNull MapCodec<EssenceTransformRecipe> codec() {
            return CODEC;
        }

        @Override
        public @NotNull StreamCodec<RegistryFriendlyByteBuf, EssenceTransformRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
