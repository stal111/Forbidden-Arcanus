package com.stal111.forbidden_arcanus.common.block.entity.clibano;

import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MaterialStorage;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MoltenMaterial;
import com.stal111.forbidden_arcanus.common.block.entity.transfer.EnhancerResourceHandler;
import com.stal111.forbidden_arcanus.common.block.entity.transfer.FuelItemHandler;
import com.stal111.forbidden_arcanus.common.essence.EssenceType;
import com.stal111.forbidden_arcanus.common.essence.storage.SingleEssenceAccess;
import com.stal111.forbidden_arcanus.common.item.enhancer.EnhancerHelper;
import com.stal111.forbidden_arcanus.common.item.enhancer.EnhancerTarget;
import com.stal111.forbidden_arcanus.common.item.enhancer.effect.ModifyEctoplasmDurationEffect;
import com.stal111.forbidden_arcanus.util.IntModifier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootContext;
import net.neoforged.neoforge.common.util.ValueIOSerializable;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemUtil;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import java.util.stream.Stream;

public class ClibanoSmeltingLogic implements ValueIOSerializable {

    public static final int ECTOPLASM_DURATION = 150;

    private final Supplier<@Nullable Level> levelSupplier;
    private final Supplier<MaterialStorage> storageSupplier;
    private final Supplier<EnhancerResourceHandler> enhancerSupplier;
    private final Runnable onChanged;

    private final FuelItemHandler fuelInventory;
    private final ItemStacksResourceHandler inputInventory;

    private List<MeltingSlot> meltingSlots = List.of(new MeltingSlot(), new MeltingSlot());

    private int litTimeRemaining;
    private int litTotalTime;
    private int ectoplasmTimeRemaining;
    private int ectoplasmDuration;
    private ClibanoFireType fireType = ClibanoFireType.FIRE;

    public ClibanoSmeltingLogic(Supplier<@Nullable Level> levelSupplier, Supplier<MaterialStorage> storageSupplier, Supplier<EnhancerResourceHandler> enhancerSupplier, Runnable onChanged) {
        this.levelSupplier = levelSupplier;
        this.storageSupplier = storageSupplier;
        this.onChanged = onChanged;
        this.fuelInventory = new FuelItemHandler(_ -> onChanged.run());
        this.inputInventory = new ItemStacksResourceHandler(2) {
            @Override
            protected void onContentsChanged(int index, ItemStack previousContents) {
                ClibanoSmeltingLogic.this.onInputChange(index, previousContents);
            }
        };
        this.enhancerSupplier = enhancerSupplier;
    }

    public TickResult tick(
            ServerLevel level,
            BlockPos pos,
            MaterialStorage storage,
            SingleEssenceAccess essenceAccess,
            ToIntFunction<ItemStack> burnDurationLookup,
            Consumer<MoltenMaterial> onMaterialProduced
    ) {
        ClibanoFireType nextFireType = this.fireType;
        boolean wasLit = this.isLit();
        boolean changed = false;

        if (this.isLit()) {
            this.litTimeRemaining--;
            changed = true;
        }

        if (this.ectoplasmTimeRemaining > 0) {
            this.ectoplasmTimeRemaining--;
            changed = true;

            if (this.ectoplasmTimeRemaining == 0) {
                nextFireType = ClibanoFireType.FIRE;
            }
        }

        boolean canSmelt = this.canSmelt();

        if (!this.isLit() && canSmelt && this.tryConsumeFuel(burnDurationLookup)) {
            changed = true;
        }

        if (this.isLit()) {
            if (this.ectoplasmTimeRemaining == 0 && !essenceAccess.getEssenceStorage().isEmpty() && canSmelt) {
                this.ectoplasmDuration = getEctoplasmDuration(this.enhancerSupplier.get(), EnhancerHelper.createContext(level, pos));
                this.ectoplasmTimeRemaining = this.ectoplasmDuration;
                nextFireType = ClibanoFireType.SOUL_FIRE;
                essenceAccess.addEssence(EssenceType.ECTOPLASM, -1);
                changed = true;
            }

            if (this.advanceMeltingSlots(level, storage, onMaterialProduced)) {
                changed = true;
            }
        } else if (this.coolDownMeltingSlots()) {
            changed = true;
        }

        boolean appearanceChanged = wasLit != this.isLit() || nextFireType != this.fireType;
        if (appearanceChanged) {
            this.changeFireType(level, nextFireType);
            changed = true;
        }

        return new TickResult(changed, appearanceChanged);
    }

    public static int getEctoplasmDuration(EnhancerResourceHandler enhancerHandler, LootContext context) {
        Stream<IntModifier> modifiers = EnhancerHelper.getEffects(enhancerHandler.getEnhancers(), EnhancerTarget.CLIBANO, context, ModifyEctoplasmDurationEffect.class)
                .map(ModifyEctoplasmDurationEffect::modifier);

        return Math.max(1, IntModifier.applyAll(ECTOPLASM_DURATION, modifiers, context));
    }

    private boolean tryConsumeFuel(ToIntFunction<ItemStack> burnDurationLookup) {
        ItemStack fuel = this.fuelInventory.getStack();
        if (fuel.isEmpty()) {
            return false;
        }

        this.litTimeRemaining = burnDurationLookup.applyAsInt(fuel);
        this.litTotalTime = this.litTimeRemaining;

        if (!this.isLit()) {
            return false;
        }

        ItemStackTemplate remainder = fuel.getCraftingRemainder();
        if (remainder != null) {
            this.fuelInventory.setStack(remainder.create());
        } else {
            fuel.shrink(1);
        }

        return true;
    }

    private boolean advanceMeltingSlots(ServerLevel level, MaterialStorage storage, Consumer<MoltenMaterial> onMaterialProduced) {
        boolean changed = false;

        for (int i = 0; i < this.meltingSlots.size(); i++) {
            MeltingSlot slot = this.meltingSlots.get(i);

            if (slot.advance()) {
                changed = true;

                if (slot.isComplete()) {
                    this.finishRecipe(level, i, storage, onMaterialProduced);
                }
            }
        }

        return changed;
    }

    private boolean coolDownMeltingSlots() {
        boolean changed = false;

        for (MeltingSlot slot : this.meltingSlots) {
            if (slot.coolDown()) {
                changed = true;
            }
        }

        return changed;
    }

    private void onInputChange(int index, ItemStack oldStack) {
        ItemStack stack = ItemUtil.getStack(this.inputInventory, index);

        if (!ItemStack.isSameItemSameComponents(stack, oldStack) && this.levelSupplier.get() instanceof ServerLevel serverLevel) {
            this.updateRecipe(serverLevel, index, this.storageSupplier.get(), true);
        }

        this.onChanged.run();
    }

    private void finishRecipe(ServerLevel level, int index, MaterialStorage storage, Consumer<MoltenMaterial> onMaterialProduced) {
        ItemStack stack = ItemUtil.getStack(this.inputInventory, index);

        this.meltingSlots.get(index).findRecipe(level, stack, this.enhancerSupplier.get()).ifPresent(recipe -> onMaterialProduced.accept(recipe.result()));

        ItemStack input = stack.copy();
        input.shrink(1);

        this.inputInventory.set(index, ItemResource.of(input), input.getCount());

        for (int i = 0; i < this.meltingSlots.size(); i++) {
            this.updateRecipe(level, i, storage, i == index);
        }
    }

    public void updateAllRecipes(ServerLevel level, MaterialStorage storage) {
        for (int i = 0; i < this.meltingSlots.size(); i++) {
            this.updateRecipe(level, i, storage, false);
        }
    }

    private void updateRecipe(ServerLevel level, int index, MaterialStorage storage, boolean resetProgress) {
        this.meltingSlots.get(index).updateRecipe(level, ItemUtil.getStack(this.inputInventory, index), storage, this.enhancerSupplier.get(), this.fireType, resetProgress);
    }

    private void changeFireType(ServerLevel level, ClibanoFireType fireType) {
        for (int i = 0; i < this.meltingSlots.size(); i++) {
            this.meltingSlots.get(i).rescaleForFireType(level, ItemUtil.getStack(this.inputInventory, i), this.enhancerSupplier.get(), fireType);
        }

        this.fireType = fireType;
    }

    public void dropContents(Level level, BlockPos pos) {
        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), this.fuelInventory.getStack());
        Containers.dropContents(level, pos, this.inputInventory.copyToList());
    }

    public boolean canSmelt() {
        return this.meltingSlots.stream().anyMatch(MeltingSlot::canSmelt);
    }

    public boolean isLit() {
        return this.litTimeRemaining > 0;
    }

    public FuelItemHandler getFuelInventory() {
        return this.fuelInventory;
    }

    public ItemStacksResourceHandler getInputInventory() {
        return this.inputInventory;
    }

    public MeltingSlot getMeltingSlot(int index) {
        return this.meltingSlots.get(index);
    }

    public int getLitTimeRemaining() {
        return this.litTimeRemaining;
    }

    public void setLitTimeRemaining(int litTimeRemaining) {
        this.litTimeRemaining = litTimeRemaining;
    }

    public int getLitTotalTime() {
        return this.litTotalTime;
    }

    public void setLitTotalTime(int litTotalTime) {
        this.litTotalTime = litTotalTime;
    }

    public int getEctoplasmTimeRemaining() {
        return this.ectoplasmTimeRemaining;
    }

    public void setEctoplasmTimeRemaining(int ectoplasmTimeRemaining) {
        this.ectoplasmTimeRemaining = ectoplasmTimeRemaining;
    }

    public int getEctoplasmDuration() {
        return this.ectoplasmDuration;
    }

    public void setEctoplasmDuration(int ectoplasmDuration) {
        this.ectoplasmDuration = ectoplasmDuration;
    }

    public ClibanoFireType getFireType() {
        return this.fireType;
    }

    public void setFireType(ClibanoFireType fireType) {
        this.fireType = fireType;
    }

    @Override
    public void serialize(ValueOutput output) {
        this.fuelInventory.serialize(output.child("fuel"));
        this.inputInventory.serialize(output.child("input"));

        output.store("melting_slots", MeltingSlot.CODEC.listOf(2, 2), this.meltingSlots);
        output.putInt("lit_time_remaining", this.litTimeRemaining);
        output.putInt("lit_total_time", this.litTotalTime);
        output.putInt("ectoplasm_time_remaining", this.ectoplasmTimeRemaining);
        output.putInt("ectoplasm_duration", this.ectoplasmDuration);
        output.store("fire_type", ClibanoFireType.CODEC, this.fireType);
    }

    @Override
    public void deserialize(ValueInput input) {
        this.fuelInventory.deserialize(input.childOrEmpty("fuel"));
        this.inputInventory.deserialize(input.childOrEmpty("input"));

        this.meltingSlots = input.read("melting_slots", MeltingSlot.CODEC.listOf(2, 2)).orElseGet(() -> List.of(new MeltingSlot(), new MeltingSlot()));
        this.litTimeRemaining = input.getIntOr("lit_time_remaining", 0);
        this.litTotalTime = input.getIntOr("lit_total_time", 0);
        this.ectoplasmTimeRemaining = input.getIntOr("ectoplasm_time_remaining", 0);
        this.ectoplasmDuration = input.getIntOr("ectoplasm_duration", ECTOPLASM_DURATION);
        this.fireType = input.read("fire_type", ClibanoFireType.CODEC).orElse(ClibanoFireType.FIRE);
    }

    public record TickResult(boolean changed, boolean appearanceChanged) {
    }
}
