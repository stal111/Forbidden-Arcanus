package com.stal111.forbidden_arcanus.common.item.crafting.input;

import com.stal111.forbidden_arcanus.common.essence.EssenceValue;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;
import org.jetbrains.annotations.NotNull;

public record EssenceTransformInput(ItemStack item, EssenceValue essenceValue) implements RecipeInput {

    @Override
    public @NotNull ItemStack getItem(int index) {
        return this.item;
    }

    @Override
    public int size() {
        return 1;
    }
}
