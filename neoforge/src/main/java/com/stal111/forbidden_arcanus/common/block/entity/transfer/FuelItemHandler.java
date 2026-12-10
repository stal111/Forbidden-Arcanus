package com.stal111.forbidden_arcanus.common.block.entity.transfer;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;

import java.util.function.Consumer;

public class FuelItemHandler extends SingleSlotResourceHandler {

    public FuelItemHandler() {
        super(false);
    }

    public FuelItemHandler(Consumer<ItemStack> onChanged) {
        super(false, onChanged);
    }

    @Override
    protected boolean isValid(ItemResource resource) {
        return resource.toStack().has(DataComponents.COOKING_FUEL);
    }
}
