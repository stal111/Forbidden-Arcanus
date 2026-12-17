package com.stal111.forbidden_arcanus.common.block.entity.clibano;

import com.stal111.forbidden_arcanus.common.block.clibano.AbstractClibanoFrameBlock;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MaterialStorage;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MoltenMaterial;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MoltenMaterialType;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.SelectedSlotState;
import com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssenceType;
import com.stal111.forbidden_arcanus.common.block.entity.transfer.FuelItemHandler;
import com.stal111.forbidden_arcanus.common.block.entity.transfer.ResultSlotItemHandler;
import com.stal111.forbidden_arcanus.common.essence.EssenceHelper;
import com.stal111.forbidden_arcanus.common.inventory.clibano.ClibanoMenu;
import com.stal111.forbidden_arcanus.common.item.crafting.ClibanoAlloyingRecipe;
import com.stal111.forbidden_arcanus.common.item.crafting.ClibanoMeltingRecipe;
import com.stal111.forbidden_arcanus.common.item.crafting.input.ClibanoAlloyingRecipeInput;
import com.stal111.forbidden_arcanus.common.network.clientbound.InsertMoltenMaterialPayload;
import com.stal111.forbidden_arcanus.core.init.ModBlockEntities;
import com.stal111.forbidden_arcanus.core.init.ModRecipeTypes;
import com.stal111.forbidden_arcanus.util.compat.ItemResource;
import com.stal111.forbidden_arcanus.util.compat.ItemStacksResourceHandler;
import com.stal111.forbidden_arcanus.util.compat.ValueInput;
import com.stal111.forbidden_arcanus.util.compat.ValueOutput;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;

public class ClibanoMainBlockEntity extends BlockEntity implements MenuProvider {

    public static final int ECTOPLASM_DURATION = 150;
    public static final int ECTOPLASM_LIMIT = 250;
    public static final int RESULT_TIME = 20;
    private static final int TRANSFER_PER_TICK = 5;

    public static final int DATA_LIT_TIME_REMAINING = 0;
    public static final int DATA_LIT_TOTAL_TIME = 1;
    public static final int DATA_COOKING_TIME_1 = 2;
    public static final int DATA_COOKING_TIME_2 = 3;
    public static final int DATA_COOKING_TOTAL_TIME_1 = 4;
    public static final int DATA_COOKING_TOTAL_TIME_2 = 5;
    public static final int DATA_ECTOPLASM_AMOUNT = 6;
    public static final int DATA_ECTOPLASM_TIME_REMAINING = 7;
    public static final int DATA_RESULT_PROGRESS = 8;
    public static final int DATA_RESULT_DURATION = 9;
    public static final int DATA_FIRE_TYPE = 10;
    public static final int DATA_COUNT = 11;

    private static final Component NAME = Component.translatable("container.forbidden_arcanus.clibano");

    private final RecipeManager.CachedCheck<SingleRecipeInput, ClibanoMeltingRecipe> quickCheck = RecipeManager.createCheck(ModRecipeTypes.CLIBANO_MELTING.get());

    private final FuelItemHandler fuelInventory = new FuelItemHandler(stack -> getBurnDuration(stack) > 0, stack -> this.setChanged());
    private final ItemStacksResourceHandler inputInventory = new ItemStacksResourceHandler(2) {
        @Override
        protected void onContentsChanged(int index, ItemStack previousContents) {
            ClibanoMainBlockEntity.this.onInputChange(index, previousContents);
        }
    };
    private final ItemStacksResourceHandler ectoplasmInventory = new ItemStacksResourceHandler(1) {
        @Override
        public boolean isValid(int index, ItemResource resource) {
            return isEctoplasmSource(resource.stack());
        }

        @Override
        protected void onContentsChanged(int index, ItemStack previousContents) {
            ClibanoMainBlockEntity.this.setChanged();
        }
    };
    private final ResultSlotItemHandler resultInventory = new ResultSlotItemHandler(stack -> this.setChanged());

    private final MaterialStorage storedMaterials = MaterialStorage.createEmpty();
    private final SelectedSlotState selectedSlotState = new SelectedSlotState(() -> {
        this.resultProgress = 0;
        this.setChanged();
    });

    private int ectoplasm;
    private int litTimeRemaining;
    private int litTotalTime;
    private int[] cookingTimes = new int[2];
    private int[] cookingTotalTimes = new int[2];
    private int ectoplasmTimeRemaining;
    private int resultProgress;
    private int resultDuration;
    private ClibanoFireType fireType = ClibanoFireType.FIRE;
    private Direction frontDirection = Direction.NORTH;

    private final ContainerData containerData = new ContainerData() {
        @Override
        public int get(int index) {
            ClibanoMainBlockEntity be = ClibanoMainBlockEntity.this;
            return switch (index) {
                case DATA_LIT_TIME_REMAINING -> be.litTimeRemaining;
                case DATA_LIT_TOTAL_TIME -> be.litTotalTime;
                case DATA_COOKING_TIME_1 -> be.cookingTimes[0];
                case DATA_COOKING_TIME_2 -> be.cookingTimes[1];
                case DATA_COOKING_TOTAL_TIME_1 -> be.cookingTotalTimes[0];
                case DATA_COOKING_TOTAL_TIME_2 -> be.cookingTotalTimes[1];
                case DATA_ECTOPLASM_AMOUNT -> be.ectoplasm;
                case DATA_ECTOPLASM_TIME_REMAINING -> be.ectoplasmTimeRemaining;
                case DATA_RESULT_PROGRESS -> be.resultProgress;
                case DATA_RESULT_DURATION -> be.resultDuration;
                case DATA_FIRE_TYPE -> be.fireType.ordinal();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            ClibanoMainBlockEntity be = ClibanoMainBlockEntity.this;
            switch (index) {
                case DATA_LIT_TIME_REMAINING -> be.litTimeRemaining = value;
                case DATA_LIT_TOTAL_TIME -> be.litTotalTime = value;
                case DATA_COOKING_TIME_1 -> be.cookingTimes[0] = value;
                case DATA_COOKING_TIME_2 -> be.cookingTimes[1] = value;
                case DATA_COOKING_TOTAL_TIME_1 -> be.cookingTotalTimes[0] = value;
                case DATA_COOKING_TOTAL_TIME_2 -> be.cookingTotalTimes[1] = value;
                case DATA_ECTOPLASM_AMOUNT -> be.ectoplasm = value;
                case DATA_ECTOPLASM_TIME_REMAINING -> be.ectoplasmTimeRemaining = value;
                case DATA_RESULT_PROGRESS -> be.resultProgress = value;
                case DATA_RESULT_DURATION -> be.resultDuration = value;
                case DATA_FIRE_TYPE -> be.fireType = ClibanoFireType.values()[Mth.clamp(value, 0, ClibanoFireType.values().length - 1)];
                default -> {
                }
            }
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public ClibanoMainBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CLIBANO_MAIN.get(), pos, state);
    }

    public static boolean isEctoplasmSource(ItemStack stack) {
        return EssenceHelper.getEssenceValue(stack).filter(value -> value.type() == EssenceType.ECTOPLASM).isPresent()
                || EssenceHelper.getEssenceStorage(stack).filter(storage -> storage.value().type() == EssenceType.ECTOPLASM).isPresent();
    }

    public static int getBurnDuration(ItemStack stack) {
        return stack.isEmpty() ? 0 : stack.getBurnTime(RecipeType.SMELTING);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ClibanoMainBlockEntity blockEntity) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        ClibanoFireType nextFireType = blockEntity.fireType;
        boolean wasLit = blockEntity.isLit();

        blockEntity.tickEctoplasmInput();

        if (blockEntity.isLit()) {
            blockEntity.litTimeRemaining--;
        }

        if (blockEntity.ectoplasmTimeRemaining > 0) {
            blockEntity.ectoplasmTimeRemaining--;
            if (blockEntity.ectoplasmTimeRemaining == 0) {
                nextFireType = ClibanoFireType.FIRE;
            }
        }

        ItemStack fuel = blockEntity.fuelInventory.getStack();
        boolean canSmelt = Arrays.stream(blockEntity.cookingTotalTimes).anyMatch(time -> time != 0);

        if (!blockEntity.isLit() && !fuel.isEmpty() && canSmelt) {
            blockEntity.litTimeRemaining = getBurnDuration(fuel);
            blockEntity.litTotalTime = blockEntity.litTimeRemaining;
            ItemStack remainder = fuel.getCraftingRemainingItem();
            ItemStack shrunk = fuel.copy();
            shrunk.shrink(1);
            blockEntity.fuelInventory.setStack(shrunk.isEmpty() && !remainder.isEmpty() ? remainder : shrunk);
        }

        if (blockEntity.isLit()) {
            if (blockEntity.ectoplasmTimeRemaining == 0 && blockEntity.ectoplasm > 0 && canSmelt) {
                blockEntity.ectoplasmTimeRemaining = ECTOPLASM_DURATION;
                nextFireType = ClibanoFireType.SOUL_FIRE;
                blockEntity.ectoplasm--;
            }

            for (int i = 0; i < blockEntity.cookingTimes.length; i++) {
                if (blockEntity.cookingTotalTimes[i] != 0 && blockEntity.cookingTimes[i] < blockEntity.cookingTotalTimes[i]) {
                    blockEntity.cookingTimes[i]++;
                    if (blockEntity.cookingTimes[i] >= blockEntity.cookingTotalTimes[i]) {
                        blockEntity.finishRecipe(serverLevel, i);
                    }
                }
            }
        } else {
            for (int i = 0; i < blockEntity.cookingTimes.length; i++) {
                if (blockEntity.cookingTimes[i] != 0) {
                    blockEntity.cookingTimes[i] = Mth.clamp(blockEntity.cookingTimes[i] - 2, 0, blockEntity.cookingTotalTimes[i]);
                }
            }
        }

        blockEntity.selectedSlotState.getSelected().ifPresent(either -> {
            either.ifLeft(type -> blockEntity.tryCreateResult(serverLevel, type));
            either.ifRight(recipeId -> blockEntity.tryCreateAlloy(serverLevel, recipeId));
        });

        if (wasLit != blockEntity.isLit() || nextFireType != blockEntity.fireType) {
            blockEntity.changeFireType(serverLevel, nextFireType);
        }
    }

    private void tickEctoplasmInput() {
        ItemStack stack = this.ectoplasmInventory.getStackInSlot(0);
        int room = ECTOPLASM_LIMIT - this.ectoplasm;
        if (stack.isEmpty() || room <= 0) {
            return;
        }
        var storage = EssenceHelper.getEssenceStorage(stack).filter(s -> s.value().type() == EssenceType.ECTOPLASM);
        if (storage.isPresent()) {
            int moved = Math.min(TRANSFER_PER_TICK, Math.min(room, storage.get().amount()));
            if (moved > 0) {
                ItemStack copy = stack.copy();
                storage.get().addEssence(copy, -moved);
                this.ectoplasm += moved;
                this.ectoplasmInventory.setStackInSlot(0, copy);
            }
            return;
        }
        EssenceHelper.getEssenceValue(stack).filter(value -> value.type() == EssenceType.ECTOPLASM && value.amount() <= room).ifPresent(value -> {
            this.ectoplasm += value.amount();
            ItemStack remainder = stack.getCraftingRemainingItem();
            ItemStack shrunk = stack.copy();
            shrunk.shrink(1);
            this.ectoplasmInventory.setStackInSlot(0, shrunk.isEmpty() ? remainder : shrunk);
        });
    }

    private boolean isLit() {
        return this.litTimeRemaining > 0;
    }

    private void onInputChange(int index, ItemStack oldStack) {
        ItemStack stack = this.inputInventory.getStackInSlot(index);
        if (!ItemStack.isSameItemSameComponents(stack, oldStack) && this.level instanceof ServerLevel serverLevel) {
            this.updateRecipe(serverLevel, index, true);
        }
        this.setChanged();
    }

    private void finishRecipe(ServerLevel level, int index) {
        ItemStack stack = this.inputInventory.getStackInSlot(index);
        this.quickCheck.getRecipeFor(new SingleRecipeInput(stack), level).ifPresent(holder -> this.insertMaterial(level, holder.value().result()));
        ItemStack input = stack.copy();
        input.shrink(1);
        this.inputInventory.setStackInSlot(index, input);
        for (int i = 0; i < this.cookingTotalTimes.length; i++) {
            this.updateRecipe(level, i, i == index);
        }
    }

    private void updateRecipe(ServerLevel level, int index, boolean resetProgress) {
        ItemStack stack = this.inputInventory.getStackInSlot(index);
        RecipeHolder<ClibanoMeltingRecipe> recipe = stack.isEmpty() ? null : this.quickCheck.getRecipeFor(new SingleRecipeInput(stack), level).orElse(null);
        boolean canSmelt = recipe != null && this.storedMaterials.canFit(recipe.value().result());
        this.cookingTotalTimes[index] = canSmelt ? recipe.value().getCookingTime(this.fireType) : 0;
        if (!canSmelt || resetProgress) {
            this.cookingTimes[index] = 0;
        }
    }

    private void changeFireType(ServerLevel level, ClibanoFireType fireType) {
        for (int i = 0; i < this.cookingTimes.length; i++) {
            int oldDuration = this.cookingTotalTimes[i];
            if (oldDuration != 0) {
                ItemStack stack = this.inputInventory.getStackInSlot(i);
                RecipeHolder<ClibanoMeltingRecipe> recipe = this.quickCheck.getRecipeFor(new SingleRecipeInput(stack), level).orElse(null);
                if (recipe != null) {
                    this.cookingTotalTimes[i] = recipe.value().getCookingTime(fireType);
                    this.cookingTimes[i] = (int) (((float) this.cookingTimes[i] / oldDuration) * this.cookingTotalTimes[i]);
                }
            }
        }
        this.fireType = fireType;
        this.updateAppearance(level);
        this.setChanged();
    }

    private void updateAppearance(Level level) {
        BlockPos front = this.worldPosition.relative(this.frontDirection);
        this.updateAppearance(level, front);
        for (Direction direction : Direction.values()) {
            if (direction.getAxis() != this.frontDirection.getAxis()) {
                this.updateAppearance(level, front.relative(direction));
            }
        }
    }

    private void updateAppearance(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof AbstractClibanoFrameBlock frameBlock) {
            level.setBlockAndUpdate(pos, frameBlock.updateAppearance(state, this.isLit(), this.fireType));
        }
    }

    public void setFrontDirection(Direction direction) {
        this.frontDirection = direction;
    }

    private boolean canAddToResultSlot(ItemStack stack) {
        ItemStack result = this.resultInventory.getStack();
        if (result.isEmpty()) {
            return true;
        }
        return ItemStack.isSameItemSameComponents(result, stack) && result.getCount() < result.getMaxStackSize();
    }

    private void addToResultSlot(ItemStack stack) {
        ItemStack result = this.resultInventory.getStack();
        if (result.isEmpty()) {
            this.resultInventory.setStack(stack.copy());
        } else {
            ItemStack grown = result.copy();
            grown.grow(stack.getCount());
            this.resultInventory.setStack(grown);
        }
    }

    private void tryCreateResult(ServerLevel level, Holder<MoltenMaterialType> type) {
        ItemStack output = type.value().createResult();
        if (this.storedMaterials.getAmount(type) >= 9 && this.canAddToResultSlot(output)) {
            this.resultProgress++;
            this.resultDuration = RESULT_TIME;
            if (this.resultProgress >= this.resultDuration) {
                this.addToResultSlot(output);
                this.insertMaterial(level, new MoltenMaterial(type, -9));
                this.resultProgress = 0;
            }
        } else {
            this.resultProgress = 0;
        }
    }

    private void tryCreateAlloy(ServerLevel level, ResourceLocation recipeId) {
        level.getRecipeManager().byKey(recipeId)
                .filter(holder -> holder.value() instanceof ClibanoAlloyingRecipe)
                .map(holder -> (ClibanoAlloyingRecipe) holder.value())
                .filter(recipe -> recipe.matches(new ClibanoAlloyingRecipeInput(this.storedMaterials.getAll()), level))
                .filter(recipe -> this.canAddToResultSlot(recipe.result()))
                .ifPresentOrElse(recipe -> {
                    this.resultProgress++;
                    this.resultDuration = recipe.duration();
                    if (this.resultProgress >= this.resultDuration) {
                        this.addToResultSlot(recipe.result());
                        recipe.requiredMaterials().forEach(material -> this.insertMaterial(level, new MoltenMaterial(material.type(), -material.amount())));
                        this.resultProgress = 0;
                    }
                }, () -> this.resultProgress = 0);
    }

    private void insertMaterial(ServerLevel level, MoltenMaterial material) {
        this.storedMaterials.insert(material);
        for (int i = 0; i < this.cookingTotalTimes.length; i++) {
            this.updateRecipe(level, i, false);
        }
        PacketDistributor.sendToPlayersTrackingChunk(level, new ChunkPos(this.getBlockPos()), new InsertMoltenMaterialPayload(this.getBlockPos(), material));
        this.setChanged();
    }

    public NonNullList<ItemStack> getDrops() {
        NonNullList<ItemStack> drops = NonNullList.create();
        drops.add(this.fuelInventory.getStack());
        drops.add(this.inputInventory.getStackInSlot(0));
        drops.add(this.inputInventory.getStackInSlot(1));
        drops.add(this.ectoplasmInventory.getStackInSlot(0));
        drops.add(this.resultInventory.getStack());
        return drops;
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.saveAdditional(tag, registries);
        ValueOutput output = ValueOutput.of(tag, registries);
        this.ectoplasmInventory.serialize(output.child("ectoplasm_input"));
        this.fuelInventory.serialize(output.child("fuel"));
        this.inputInventory.serialize(output.child("input"));
        this.resultInventory.serialize(output.child("result"));
        output.store("stored_materials", MaterialStorage.CODEC, this.storedMaterials);
        this.selectedSlotState.serialize(output);
        output.putInt("ectoplasm", this.ectoplasm);
        output.putInt("lit_time_remaining", this.litTimeRemaining);
        output.putInt("lit_total_time", this.litTotalTime);
        output.putIntArray("cooking_times_spent", this.cookingTimes);
        output.putIntArray("cooking_total_times", this.cookingTotalTimes);
        output.putInt("ectoplasm_time_remaining", this.ectoplasmTimeRemaining);
        output.putInt("result_progress", this.resultProgress);
        output.store("fire_type", ClibanoFireType.CODEC, this.fireType);
        output.store("front_direction", Direction.CODEC, this.frontDirection);
    }

    @Override
    protected void loadAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.loadAdditional(tag, registries);
        ValueInput input = ValueInput.of(tag, registries);
        this.ectoplasmInventory.deserialize(input.childOrEmpty("ectoplasm_input"));
        this.fuelInventory.deserialize(input.childOrEmpty("fuel"));
        this.inputInventory.deserialize(input.childOrEmpty("input"));
        this.resultInventory.deserialize(input.childOrEmpty("result"));
        input.read("stored_materials", MaterialStorage.CODEC).ifPresent(this.storedMaterials::replaceWith);
        this.selectedSlotState.deserialize(input);
        this.ectoplasm = input.getIntOr("ectoplasm", 0);
        this.litTimeRemaining = input.getIntOr("lit_time_remaining", 0);
        this.litTotalTime = input.getIntOr("lit_total_time", 0);
        this.cookingTimes = input.getIntArray("cooking_times_spent").filter(array -> array.length == 2).orElse(new int[2]);
        this.cookingTotalTimes = input.getIntArray("cooking_total_times").filter(array -> array.length == 2).orElse(new int[2]);
        this.ectoplasmTimeRemaining = input.getIntOr("ectoplasm_time_remaining", 0);
        this.resultProgress = input.getIntOr("result_progress", 0);
        input.read("fire_type", ClibanoFireType.CODEC).ifPresent(type -> this.fireType = type);
        input.read("front_direction", Direction.CODEC).ifPresent(direction -> this.frontDirection = direction);
    }

    public MaterialStorage getStoredMaterials() {
        return this.storedMaterials;
    }

    public SelectedSlotState getSelectedSlotState() {
        return this.selectedSlotState;
    }

    @Override
    public @NotNull Component getDisplayName() {
        return NAME;
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, @NotNull Inventory playerInventory, @NotNull Player player) {
        return new ClibanoMenu(containerId, playerInventory, this.fuelInventory, this.inputInventory, this.ectoplasmInventory, this.resultInventory, this.containerData,
                ContainerLevelAccess.create(this.level, this.getBlockPos()), this.storedMaterials, this.selectedSlotState);
    }
}
