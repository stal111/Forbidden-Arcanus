package com.stal111.forbidden_arcanus.common.block.entity.clibano;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MaterialStorage;
import com.stal111.forbidden_arcanus.common.item.crafting.ClibanoMeltingRecipe;
import com.stal111.forbidden_arcanus.core.init.ModRecipeTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;

import java.util.Optional;

public class MeltingSlot {

    public static final Codec<MeltingSlot> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("cooking_time").forGetter(MeltingSlot::getCookingTime),
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("total_time").forGetter(MeltingSlot::getTotalTime)
    ).apply(instance, MeltingSlot::new));

    private final RecipeManager.CachedCheck<SingleRecipeInput, ClibanoMeltingRecipe> quickCheck = RecipeManager.createCheck(ModRecipeTypes.CLIBANO_MELTING.get());

    private int cookingTime;
    private int totalTime;

    public MeltingSlot() {
    }

    public MeltingSlot(int cookingTime, int totalTime) {
        this.cookingTime = cookingTime;
        this.totalTime = totalTime;
    }

    public boolean canSmelt() {
        return this.totalTime > 0;
    }

    public boolean advance() {
        if (this.totalTime > 0 && this.cookingTime < this.totalTime) {
            this.cookingTime++;
            return true;
        }
        return false;
    }

    public boolean isComplete() {
        return this.totalTime > 0 && this.cookingTime >= this.totalTime;
    }

    public boolean coolDown() {
        if (this.cookingTime > 0) {
            this.cookingTime = Mth.clamp(this.cookingTime - 2, 0, this.totalTime);
            return true;
        }
        return false;
    }

    public Optional<ClibanoMeltingRecipe> findRecipe(ServerLevel level, ItemStack stack) {
        return this.quickCheck.getRecipeFor(new SingleRecipeInput(stack), level).map(RecipeHolder::value);
    }

    public void updateRecipe(ServerLevel level, ItemStack stack, MaterialStorage storage, ClibanoFireType fireType, boolean resetProgress) {
        ClibanoMeltingRecipe recipe = this.findRecipe(level, stack).orElse(null);
        boolean canSmelt = recipe != null && storage.canFit(recipe.result());

        this.totalTime = canSmelt ? recipe.getCookingTime(fireType) : 0;

        if (!canSmelt || resetProgress) {
            this.cookingTime = 0;
        }
    }

    public void rescaleForFireType(ServerLevel level, ItemStack stack, ClibanoFireType fireType) {
        if (this.totalTime == 0) {
            return;
        }

        int oldDuration = this.totalTime;
        this.findRecipe(level, stack).ifPresent(recipe -> {
            this.totalTime = recipe.getCookingTime(fireType);
            this.cookingTime = (int) (((float) this.cookingTime / oldDuration) * this.totalTime);
        });
    }

    public int getCookingTime() {
        return this.cookingTime;
    }

    public void setCookingTime(int cookingTime) {
        this.cookingTime = cookingTime;
    }

    public int getTotalTime() {
        return this.totalTime;
    }

    public void setTotalTime(int totalTime) {
        this.totalTime = totalTime;
    }
}
