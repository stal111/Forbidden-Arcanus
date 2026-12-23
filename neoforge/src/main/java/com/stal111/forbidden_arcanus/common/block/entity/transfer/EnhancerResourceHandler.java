package com.stal111.forbidden_arcanus.common.block.entity.transfer;

import com.stal111.forbidden_arcanus.common.item.enhancer.EnhancerDefinition;
import com.stal111.forbidden_arcanus.common.item.enhancer.EnhancerHelper;
import com.stal111.forbidden_arcanus.common.item.enhancer.EnhancerTarget;
import com.stal111.forbidden_arcanus.common.item.enhancer.effect.ReplaceEnhancerEffect;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.loot.LootContext;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;

import java.util.Optional;
import java.util.function.Consumer;

public class EnhancerResourceHandler extends ItemStacksResourceHandler {

    private final Runnable onChanged;
    private HolderSet<EnhancerDefinition> enhancers = HolderSet.empty();

    public EnhancerResourceHandler(int size) {
        this(size, () -> {});
    }

    public EnhancerResourceHandler(int size, Runnable onChanged) {
        super(size);
        this.onChanged = onChanged;
    }

    @Override
    protected int getCapacity(int index, ItemResource resource) {
        return 1;
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        Optional<Holder<EnhancerDefinition>> enhancer = EnhancerHelper.getEnhancerHolder(resource.toStack());

        if (enhancer.isEmpty()) {
            return false;
        }

        Holder<EnhancerDefinition> holder = enhancer.get();

        return !this.enhancers.contains(holder) || EnhancerHelper.getEnhancerHolder(this.stacks.get(index)).filter(holder::equals).isPresent();
    }

    @Override
    protected void onContentsChanged(int index, ItemStack previousContents) {
        super.onContentsChanged(index, previousContents);

        this.updateEnhancers();
        this.onChanged.run();
    }

    @Override
    public void deserialize(ValueInput input) {
        super.deserialize(input);

        this.updateEnhancers();
    }

    private void updateEnhancers() {
        var enhancers = this.stacks.stream()
                .map(EnhancerHelper::getEnhancerHolder)
                .flatMap(Optional::stream)
                .distinct()
                .toList();

        this.enhancers = HolderSet.direct(enhancers);
    }

    public HolderSet<EnhancerDefinition> getEnhancers() {
        return this.enhancers;
    }

    public void applyReplacements(EnhancerTarget target, LootContext context, Consumer<ItemStack> onOverflow) {
        for (int i = 0; i < this.size(); i++) {
            Optional<EnhancerDefinition> enhancer = EnhancerHelper.getEnhancer(this.stacks.get(i));

            if (enhancer.isEmpty()) {
                continue;
            }

            Optional<ReplaceEnhancerEffect> replacement = enhancer.get()
                    .getEffects(target, context)
                    .filter(ReplaceEnhancerEffect.class::isInstance)
                    .map(ReplaceEnhancerEffect.class::cast)
                    .findFirst();

            if (replacement.isPresent()) {
                ItemStack result = replacement.get().createReplacement();

                if (result.isEmpty()) {
                    this.set(i, ItemResource.EMPTY, 0);
                } else {
                    ItemResource resource = ItemResource.of(result);

                    if (this.isValid(i, resource)) {
                        this.set(i, resource, result.getCount());
                    } else {
                        this.set(i, ItemResource.EMPTY, 0);
                        onOverflow.accept(result);
                    }
                }
            }
        }
    }
}
