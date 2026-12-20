package com.stal111.forbidden_arcanus.common.item.crafting.input;

import com.stal111.forbidden_arcanus.common.item.enhancer.EnhancerDefinition;
import net.minecraft.core.HolderSet;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

public record ClibanoMeltingRecipeInput(ItemStack item, HolderSet<EnhancerDefinition> enhancers) implements RecipeInput {
    public ItemStack getItem(int index) {
        if (index != 0) {
            throw new IllegalArgumentException("No item for index " + index);
        } else {
            return this.item;
        }
    }

    public int size() {
        return 1;
    }
}
