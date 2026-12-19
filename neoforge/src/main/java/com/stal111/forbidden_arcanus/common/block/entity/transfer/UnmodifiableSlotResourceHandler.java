package com.stal111.forbidden_arcanus.common.block.entity.transfer;

import com.stal111.forbidden_arcanus.util.compat.ItemResource;
import net.minecraft.world.item.ItemStack;

import java.util.function.Consumer;

public class UnmodifiableSlotResourceHandler extends SingleSlotResourceHandler {

    public UnmodifiableSlotResourceHandler(boolean singleCapacity) {
        super(singleCapacity);
    }

    public UnmodifiableSlotResourceHandler(boolean singleCapacity, Consumer<ItemStack> onChanged) {
        super(singleCapacity, onChanged);
    }

    @Override
    protected boolean isValid(ItemResource resource) {
        return false;
    }
}
