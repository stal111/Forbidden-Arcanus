package com.stal111.forbidden_arcanus.common.block.entity.transfer;

import com.stal111.forbidden_arcanus.common.essence.EssenceType;
import com.stal111.forbidden_arcanus.common.essence.EssenceTypePredicate;
import com.stal111.forbidden_arcanus.common.essence.source.EssenceSource;
import com.stal111.forbidden_arcanus.common.essence.storage.EssenceAccess;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemUtil;

import java.util.Arrays;
import java.util.List;

public class EssenceInputResourceHandler extends ItemStacksResourceHandler {

    private final List<EssenceTypePredicate> acceptedTypes;

    public EssenceInputResourceHandler(EssenceType... essenceTypes) {
        this(Arrays.stream(essenceTypes).map(EssenceTypePredicate::of).toList());
    }

    public EssenceInputResourceHandler(EssenceTypePredicate... acceptedTypes) {
        this(List.of(acceptedTypes));
    }

    public EssenceInputResourceHandler(List<EssenceTypePredicate> acceptedTypes) {
        super(acceptedTypes.size());
        this.acceptedTypes = List.copyOf(acceptedTypes);
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        return EssenceSource.findValidSource(resource.toStack(), this.acceptedTypes.get(index)).isPresent();
    }

    public void tick(EssenceAccess essenceAccess) {
        for (int i = 0; i < this.acceptedTypes.size(); i++) {
            ItemStack stack = ItemUtil.getStack(this, i);

            if (stack.isEmpty()) {
                continue;
            }

            int slot = i;

            EssenceSource.findValidSource(stack, this.acceptedTypes.get(i)).ifPresent(match -> {
                EssenceType essenceType = match.type();

                if (!essenceAccess.supports(essenceType) || essenceAccess.isEssenceFull(essenceType)) {
                    return;
                }

                EssenceSource source = match.source();
                int value = source.getExtractionRate(stack, essenceType);

                essenceAccess.addEssence(essenceType, value);

                ItemStack result = source.finishExtraction(stack, value);
                this.set(slot, ItemResource.of(result), result.getCount());
            });
        }
    }
}
