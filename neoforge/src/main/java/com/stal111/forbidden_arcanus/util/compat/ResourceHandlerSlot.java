package com.stal111.forbidden_arcanus.util.compat;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

public class ResourceHandlerSlot extends SlotItemHandler {

    @FunctionalInterface
    public interface Setter {
        void set(int index, ItemResource resource, int amount);
    }

    public ResourceHandlerSlot(IItemHandler handler, Setter setter, int index, int x, int y) {
        super(handler, index, x, y);
    }

    public ResourceHandlerSlot setBackground(ResourceLocation sprite) {
        return this;
    }
}
