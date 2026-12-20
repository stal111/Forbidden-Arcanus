package com.stal111.forbidden_arcanus.common.block.entity.clibano;

import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MaterialStorage;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MoltenMaterial;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MoltenMaterialType;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.SelectedOutput;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.SelectedSlotState;
import com.stal111.forbidden_arcanus.common.block.entity.transfer.EnhancerResourceHandler;
import com.stal111.forbidden_arcanus.common.block.entity.transfer.ResultSlotItemHandler;
import com.stal111.forbidden_arcanus.common.item.crafting.ClibanoMeltingRecipe;
import com.stal111.forbidden_arcanus.common.item.crafting.input.ClibanoAlloyingRecipeInput;
import com.stal111.forbidden_arcanus.core.init.ModRecipeTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.util.ValueIOSerializable;
import net.neoforged.neoforge.transfer.item.ItemUtil;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class ClibanoCastingLogic implements ValueIOSerializable {

    public static final int DEFAULT_RESULT_TIME = 20;

    private final ResultSlotItemHandler resultInventory;
    private final SelectedSlotState selectedSlotState;

    private final Supplier<EnhancerResourceHandler> enhancerSupplier;

    private int progress;
    private int duration;

    public ClibanoCastingLogic(Runnable onChanged, Supplier<EnhancerResourceHandler> enhancerSupplier) {
        this.resultInventory = new ResultSlotItemHandler(_ -> onChanged.run());
        this.selectedSlotState = new SelectedSlotState(() -> {
            this.progress = 0;
            onChanged.run();
        });
        this.enhancerSupplier = enhancerSupplier;
    }

    public boolean tick(ServerLevel level, MaterialStorage storage, Consumer<MoltenMaterial> onMaterialConsumed) {
        int previousProgress = this.progress;

        this.selectedSlotState.getSelected().ifPresent(selection -> {
            switch (selection) {
                case SelectedOutput.Material(var type) -> this.tryCastMaterial(storage, type, onMaterialConsumed);
                case SelectedOutput.Alloy(var recipeKey) -> this.tryCastAlloy(level, storage, recipeKey, onMaterialConsumed);
            }
        });

        return this.progress != previousProgress;
    }

    private void tryCastMaterial(MaterialStorage storage, Holder<MoltenMaterialType> type, Consumer<MoltenMaterial> onMaterialConsumed) {
        if (storage.getAmount(type) < MoltenMaterial.INGOT_AMOUNT) {
            this.progress = 0;
            return;
        }

        this.advanceCasting(
                type.value().result(),
                DEFAULT_RESULT_TIME,
                () -> onMaterialConsumed.accept(new MoltenMaterial(type, -MoltenMaterial.INGOT_AMOUNT))
        );
    }

    private void tryCastAlloy(ServerLevel level, MaterialStorage storage, ResourceKey<Recipe<?>> recipeKey, Consumer<MoltenMaterial> onMaterialConsumed) {
        level.recipeAccess().getRecipeFor(ModRecipeTypes.CLIBANO_ALLOYING.get(), new ClibanoAlloyingRecipeInput(storage, enhancerSupplier.get().getEnhancers()), level, recipeKey)
                .map(RecipeHolder::value)
                .ifPresentOrElse(
                        recipe -> this.advanceCasting(recipe.result(), recipe.duration(), () -> {
                            for (MoltenMaterial required : recipe.requiredMaterials()) {
                                onMaterialConsumed.accept(new MoltenMaterial(required.type(), -required.amount()));
                            }
                        }),
                        () -> this.progress = 0
                );
    }

    private void advanceCasting(ItemStackTemplate output, int duration, Runnable onComplete) {
        if (!this.canAddToResultSlot(output)) {
            this.progress = 0;
            return;
        }

        this.progress++;
        this.duration = duration;

        if (this.progress >= this.duration) {
            this.addToResultSlot(output);
            onComplete.run();
            this.progress = 0;
        }
    }

    private boolean canAddToResultSlot(ItemStackTemplate template) {
        ItemStack result = this.resultInventory.getStack();

        if (result.isEmpty()) {
            return true;
        }
        if (!ItemStack.isSameItemSameComponents(result, template)) {
            return false;
        }

        return result.getCount() < result.getMaxStackSize();
    }

    private void addToResultSlot(ItemStackTemplate template) {
        ItemStack result = this.resultInventory.getStack();

        if (result.isEmpty()) {
            this.resultInventory.setStack(template.create());
        } else if (ItemStack.isSameItemSameComponents(result, template)) {
            result.grow(1);
            this.resultInventory.setStack(result);
        }
    }

    public void dropContents(Level level, BlockPos pos) {
        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), this.resultInventory.getStack());
    }

    public ResultSlotItemHandler getResultInventory() {
        return this.resultInventory;
    }

    public SelectedSlotState getSelectedSlotState() {
        return this.selectedSlotState;
    }

    public int getProgress() {
        return this.progress;
    }

    public void setProgress(int progress) {
        this.progress = progress;
    }

    public int getDuration() {
        return this.duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    @Override
    public void serialize(ValueOutput output) {
        this.resultInventory.serialize(output.child("result"));
        this.selectedSlotState.serialize(output);

        output.putInt("progress", this.progress);
        output.putInt("duration", this.duration);
    }

    @Override
    public void deserialize(ValueInput input) {
        this.resultInventory.deserialize(input.childOrEmpty("result"));
        this.selectedSlotState.deserialize(input);

        this.progress = input.getIntOr("progress", 0);
        this.duration = input.getIntOr("duration", 0);
    }
}
