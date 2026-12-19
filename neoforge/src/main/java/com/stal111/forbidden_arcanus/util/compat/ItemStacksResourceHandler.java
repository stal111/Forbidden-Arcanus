package com.stal111.forbidden_arcanus.util.compat;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

public class ItemStacksResourceHandler extends ItemStackHandler {

    private final ItemStack[] previous;

    public ItemStacksResourceHandler(int size) {
        super(size);
        this.previous = new ItemStack[size];
    }

    protected int getCapacity(int index, ItemResource resource) {
        return resource.stack().getMaxStackSize();
    }

    public boolean isValid(int index, ItemResource resource) {
        return true;
    }

    protected void onContentsChanged(int index, ItemStack previousContents) {
    }

    @Override
    protected final void onContentsChanged(int slot) {
        ItemStack before = this.previous[slot];
        this.onContentsChanged(slot, before == null ? ItemStack.EMPTY : before);
    }

    private void remember(int slot) {
        this.previous[slot] = this.stacks.get(slot).copy();
    }

    @Override
    public void setStackInSlot(int slot, @NotNull ItemStack stack) {
        this.remember(slot);
        super.setStackInSlot(slot, stack);
    }

    @Override
    public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
        if (!simulate) {
            this.remember(slot);
        }
        return super.insertItem(slot, stack, simulate);
    }

    @Override
    public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (!simulate) {
            this.remember(slot);
        }
        return super.extractItem(slot, amount, simulate);
    }

    @Override
    public int getStackLimit(int slot, @NotNull ItemStack stack) {
        return Math.min(this.getSlotLimit(slot), this.getCapacity(slot, ItemResource.of(stack)));
    }

    @Override
    public boolean isItemValid(int slot, @NotNull ItemStack stack) {
        return this.isValid(slot, ItemResource.of(stack));
    }

    public void set(int index, ItemResource resource, int amount) {
        this.setStackInSlot(index, resource.toStack(amount));
    }

    public int size() {
        return this.getSlots();
    }

    public ItemStack getStack(int index) {
        return this.getStackInSlot(index);
    }

    public void serialize(ValueOutput output) {
        output.tag().merge(this.serializeNBT(output.lookup()));
    }

    public void deserialize(ValueInput input) {
        this.deserializeNBT(input.lookup(), input.tag());
    }
}
