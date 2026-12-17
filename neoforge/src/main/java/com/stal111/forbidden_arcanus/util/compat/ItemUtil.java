package com.stal111.forbidden_arcanus.util.compat;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

public final class ItemUtil {

    private ItemUtil() {
    }

    public static ItemStack getStack(IItemHandler handler, int index) {
        return handler.getStackInSlot(index);
    }
}
