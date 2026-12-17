package com.stal111.forbidden_arcanus.common.block.entity.transfer;

import com.stal111.forbidden_arcanus.util.compat.ItemResource;
import com.stal111.forbidden_arcanus.util.compat.ItemStacksResourceHandler;
import com.stal111.forbidden_arcanus.util.compat.ValueInput;
import com.stal111.forbidden_arcanus.util.compat.ValueOutput;
import net.minecraft.world.item.ItemStack;

import java.util.function.Consumer;

public class SingleSlotResourceHandler extends ItemStacksResourceHandler {

    private final Consumer<ItemStack> onChanged;
    private final boolean singleCapacity;

    public SingleSlotResourceHandler(boolean singleCapacity) {
        this(singleCapacity, stack -> {});
    }

    public SingleSlotResourceHandler(boolean singleCapacity, Consumer<ItemStack> onChanged) {
        super(1);
        this.onChanged = onChanged;
        this.singleCapacity = singleCapacity;
    }

    public ItemStack getStack() {
        return this.getStackInSlot(0);
    }

    public void setStack(ItemStack stack) {
        this.setStackInSlot(0, stack);
    }

    protected boolean isValid(ItemResource resource) {
        return true;
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        return this.isValid(resource);
    }

    @Override
    protected int getCapacity(int index, ItemResource resource) {
        return this.singleCapacity ? 1 : super.getCapacity(index, resource);
    }

    @Override
    protected void onContentsChanged(int index, ItemStack previousContents) {
        if (!ItemStack.matches(previousContents, this.getStack())) {
            this.onChanged.accept(this.getStack());
        }
    }

    public void serialize(String key, ValueOutput output) {
        if (!this.getStack().isEmpty()) {
            output.store(key, ItemStack.CODEC, this.getStack());
        }
    }

    public void deserialize(String key, ValueInput input) {
        this.stacks.set(0, input.read(key, ItemStack.CODEC).orElse(ItemStack.EMPTY));
    }
}
