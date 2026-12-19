package com.stal111.forbidden_arcanus.util.compat;

import net.minecraft.world.item.ItemStack;

public record ItemResource(ItemStack stack) {

    public static final ItemResource EMPTY = new ItemResource(ItemStack.EMPTY);

    public static ItemResource of(ItemStack stack) {
        return stack.isEmpty() ? EMPTY : new ItemResource(stack.copyWithCount(1));
    }

    public boolean isEmpty() {
        return this.stack.isEmpty();
    }

    public ItemStack toStack() {
        return this.stack.copy();
    }

    public ItemStack toStack(int amount) {
        return amount <= 0 ? ItemStack.EMPTY : this.stack.copyWithCount(amount);
    }
}
