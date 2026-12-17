package com.stal111.forbidden_arcanus.common.item.crafting;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MoltenMaterial;
import com.stal111.forbidden_arcanus.common.item.crafting.input.ClibanoAlloyingRecipeInput;
import com.stal111.forbidden_arcanus.core.init.ModBlocks;
import com.stal111.forbidden_arcanus.core.init.ModRecipeSerializers;
import com.stal111.forbidden_arcanus.core.init.ModRecipeTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public record ClibanoAlloyingRecipe(List<MoltenMaterial> requiredMaterials, ItemStack result, int duration) implements Recipe<ClibanoAlloyingRecipeInput> {

    public static final MapCodec<ClibanoAlloyingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            MoltenMaterial.CODEC.listOf().fieldOf("required_materials").forGetter(ClibanoAlloyingRecipe::requiredMaterials),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(ClibanoAlloyingRecipe::result),
            ExtraCodecs.POSITIVE_INT.fieldOf("duration").forGetter(ClibanoAlloyingRecipe::duration)
    ).apply(instance, ClibanoAlloyingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClibanoAlloyingRecipe> STREAM_CODEC = StreamCodec.composite(
            MoltenMaterial.STREAM_CODEC.apply(ByteBufCodecs.list()), ClibanoAlloyingRecipe::requiredMaterials,
            ItemStack.STREAM_CODEC, ClibanoAlloyingRecipe::result,
            ByteBufCodecs.INT, ClibanoAlloyingRecipe::duration,
            ClibanoAlloyingRecipe::new
    );

    @Override
    public boolean matches(@NotNull ClibanoAlloyingRecipeInput input, @NotNull Level level) {
        for (MoltenMaterial required : this.requiredMaterials) {
            if (input.materials().stream().noneMatch(material -> material.type().equals(required.type()) && material.amount() >= required.amount())) {
                return false;
            }
        }
        return true;
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull ClibanoAlloyingRecipeInput input, HolderLookup.@NotNull Provider registries) {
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
    public @NotNull ItemStack getToastSymbol() {
        return new ItemStack(ModBlocks.CLIBANO_CORE.get());
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() {
        return ModRecipeSerializers.CLIBANO_ALLOYING.get();
    }

    @Override
    public @NotNull RecipeType<?> getType() {
        return ModRecipeTypes.CLIBANO_ALLOYING.get();
    }

    public static class Serializer implements RecipeSerializer<ClibanoAlloyingRecipe> {

        @Override
        public @NotNull MapCodec<ClibanoAlloyingRecipe> codec() {
            return CODEC;
        }

        @Override
        public @NotNull StreamCodec<RegistryFriendlyByteBuf, ClibanoAlloyingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
