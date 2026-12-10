package com.stal111.forbidden_arcanus.common.block.entity.clibano;

import com.stal111.forbidden_arcanus.common.block.clibano.AbstractClibanoFrameBlock;
import com.stal111.forbidden_arcanus.common.block.clibano.ClibanoMainPartBlock;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MaterialStorage;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MoltenMaterial;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MoltenMaterialType;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.SelectedOutput;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.SelectedSlotState;
import com.stal111.forbidden_arcanus.common.block.entity.transfer.EssenceInputResourceHandler;
import com.stal111.forbidden_arcanus.common.block.entity.transfer.ResultSlotItemHandler;
import com.stal111.forbidden_arcanus.common.essence.EssenceType;
import com.stal111.forbidden_arcanus.common.essence.storage.EssenceStorage;
import com.stal111.forbidden_arcanus.common.essence.storage.EssenceStorages;
import com.stal111.forbidden_arcanus.common.essence.storage.SingleEssenceAccess;
import com.stal111.forbidden_arcanus.common.inventory.ClibanoMenu;
import com.stal111.forbidden_arcanus.common.item.crafting.input.ClibanoAlloyingRecipeInput;
import com.stal111.forbidden_arcanus.core.init.ModBlockEntities;
import com.stal111.forbidden_arcanus.core.init.ModRecipeTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.SlotProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.loot.NeoForgeLootContextParams;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemUtil;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * Clibano Main Block Entity <br>
 * Forbidden Arcanus - com.stal111.forbidden_arcanus.common.block.entity.clibano.ClibanoMainBlockEntity
 *
 * @author stal111
 * @since 2022-05-22
 */
public class ClibanoMainBlockEntity extends BlockEntity implements MenuProvider, SingleEssenceAccess, SlotProvider {

    public static final int RESULT_TIME = 20;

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

    private final ClibanoSmeltingLogic smeltingLogic = new ClibanoSmeltingLogic(this::getLevel, this::getStoredMaterials, this::setChanged);
    private final EssenceInputResourceHandler essenceInputInventory = new EssenceInputResourceHandler(EssenceType.ECTOPLASM);
    private final ResultSlotItemHandler resultInventory = new ResultSlotItemHandler(_ -> this.setChanged());

    private MaterialStorage storedMaterials = MaterialStorage.createEmpty();
    private EssenceStorage essenceStorage = EssenceStorages.CLIBANO_ECTOPLASM_EMPTY;
    private final SelectedSlotState selectedSlotState = new SelectedSlotState(() -> {
        this.resultProgress = 0;
        this.setChanged();
    });

    private int resultProgress = 0;
    private int resultDuration = 0;

    private final ContainerData containerData = new ContainerData() {
        @Override
        public int get(int index) {
            ClibanoMainBlockEntity blockEntity = ClibanoMainBlockEntity.this;

            return switch (index) {
                case DATA_LIT_TIME_REMAINING -> blockEntity.smeltingLogic.getLitTimeRemaining();
                case DATA_LIT_TOTAL_TIME -> blockEntity.smeltingLogic.getLitTotalTime();
                case DATA_COOKING_TIME_1 -> blockEntity.smeltingLogic.getMeltingSlot(0).getCookingTime();
                case DATA_COOKING_TIME_2 -> blockEntity.smeltingLogic.getMeltingSlot(1).getCookingTime();
                case DATA_COOKING_TOTAL_TIME_1 -> blockEntity.smeltingLogic.getMeltingSlot(0).getTotalTime();
                case DATA_COOKING_TOTAL_TIME_2 -> blockEntity.smeltingLogic.getMeltingSlot(1).getTotalTime();
                case DATA_ECTOPLASM_AMOUNT -> blockEntity.getEssenceAmount(EssenceType.ECTOPLASM);
                case DATA_ECTOPLASM_TIME_REMAINING -> blockEntity.smeltingLogic.getEctoplasmTimeRemaining();
                case DATA_RESULT_PROGRESS -> blockEntity.resultProgress;
                case DATA_RESULT_DURATION -> blockEntity.resultDuration;
                case DATA_FIRE_TYPE -> blockEntity.smeltingLogic.getFireType().ordinal();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            ClibanoMainBlockEntity blockEntity = ClibanoMainBlockEntity.this;

            switch (index) {
                case DATA_LIT_TIME_REMAINING -> blockEntity.smeltingLogic.setLitTimeRemaining(value);
                case DATA_LIT_TOTAL_TIME -> blockEntity.smeltingLogic.setLitTotalTime(value);
                case DATA_COOKING_TIME_1 -> blockEntity.smeltingLogic.getMeltingSlot(0).setCookingTime(value);
                case DATA_COOKING_TIME_2 -> blockEntity.smeltingLogic.getMeltingSlot(1).setCookingTime(value);
                case DATA_COOKING_TOTAL_TIME_1 -> blockEntity.smeltingLogic.getMeltingSlot(0).setTotalTime(value);
                case DATA_COOKING_TOTAL_TIME_2 -> blockEntity.smeltingLogic.getMeltingSlot(1).setTotalTime(value);
                case DATA_ECTOPLASM_AMOUNT -> blockEntity.setEssenceAmount(EssenceType.ECTOPLASM, value);
                case DATA_ECTOPLASM_TIME_REMAINING -> blockEntity.smeltingLogic.setEctoplasmTimeRemaining(value);
                case DATA_RESULT_PROGRESS -> blockEntity.resultProgress = value;
                case DATA_RESULT_DURATION -> blockEntity.resultDuration = value;
                case DATA_FIRE_TYPE -> blockEntity.smeltingLogic.setFireType(ClibanoFireType.values()[value]);
            }
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    private Direction frontDirection = Direction.NORTH;

    public ClibanoMainBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CLIBANO_MAIN.get(), pos, state);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);

        if (this.level != null) {
            this.smeltingLogic.dropContents(this.level, pos);
            Containers.dropItemStack(this.level, pos.getX(), pos.getY(), pos.getZ(), this.resultInventory.getStack());
            Containers.dropContents(this.level, pos, this.essenceInputInventory.copyToList());

            ClibanoMainPartBlock.dismantle(this.level, pos);
        }
    }

    public static void serverTick(ServerLevel level, BlockPos pos, BlockState state, ClibanoMainBlockEntity blockEntity) {
        blockEntity.essenceInputInventory.tick(blockEntity);

        ClibanoSmeltingLogic.TickResult smeltingResult = blockEntity.smeltingLogic.tick(
                level,
                blockEntity.storedMaterials,
                blockEntity,
                fuel -> blockEntity.getBurnDuration(fuel, level),
                material -> blockEntity.insertMaterial(level, material)
        );
        boolean changed = smeltingResult.changed();

        int previousResultProgress = blockEntity.resultProgress;
        blockEntity.selectedSlotState.getSelected().ifPresent(selection -> {
            switch (selection) {
                case SelectedOutput.Material(var type) -> blockEntity.tryCreateResult(level, type);
                case SelectedOutput.Alloy(var recipeKey) -> blockEntity.tryCreateAlloy(level, recipeKey);
            }
        });
        if (blockEntity.resultProgress != previousResultProgress) {
            changed = true;
        }

        if (smeltingResult.appearanceChanged()) {
            blockEntity.updateAppearance(level);
        }

        if (changed) {
            blockEntity.setChanged();
        }
    }

    /**
     * Updates the appearance of the clibano frame blocks around the main clibano block.
     *
     * @param level the level the clibano is in
     */
    private void updateAppearance(Level level) {
        BlockPos front = this.worldPosition.relative(this.frontDirection);

        this.updateAppearance(level, front);

        for (Direction direction : Direction.values()) {
            if (direction.getAxis() != this.frontDirection.getAxis()) {
                this.updateAppearance(level, front.relative(direction));
            }
        }
    }

    /**
     * Updates the appearance of the clibano frame block at the given position.
     *
     * @param level the level the clibano is in
     * @param pos   the position of the block
     */
    private void updateAppearance(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);

        if (state.getBlock() instanceof AbstractClibanoFrameBlock clibanoFrameBlock) {
            level.setBlockAndUpdate(pos, clibanoFrameBlock.updateAppearance(state, this.smeltingLogic.isLit(), this.smeltingLogic.getFireType()));
        }
    }

    public void setFrontDirection(Direction direction) {
        this.frontDirection = direction;
    }

    private void tryCreateResult(ServerLevel level, Holder<MoltenMaterialType> type) {
        if (this.storedMaterials.getAmount(type) >= MoltenMaterial.INGOT_AMOUNT && this.canAddToResultSlot(type.value().result())) {
            ItemStack result = this.resultInventory.getStack();

            this.resultProgress++;
            this.resultDuration = RESULT_TIME;

            if (this.resultProgress >= this.resultDuration) {
                if (result.isEmpty()) {
                    this.resultInventory.setStack(type.value().result().create());
                } else if (ItemStack.isSameItemSameComponents(result, type.value().result())) {
                    result.grow(1);
                    this.resultInventory.setStack(result);
                }

                this.insertMaterial(level, new MoltenMaterial(type, -MoltenMaterial.INGOT_AMOUNT));
                this.resultProgress = 0;
            }
        } else {
            this.resultProgress = 0;
        }
    }

    private boolean canAddToResultSlot(ItemStackTemplate itemStackTemplate) {
        ItemStack result = this.resultInventory.getStack();

        if (result.isEmpty()) {
            return true;
        } else if (!ItemStack.isSameItemSameComponents(result, itemStackTemplate)) {
            return false;
        }

        return result.getCount() < result.getMaxStackSize();
    }

    private void tryCreateAlloy(ServerLevel level, ResourceKey<Recipe<?>> resourceKey) {
        level.recipeAccess().getRecipeFor(ModRecipeTypes.CLIBANO_ALLOYING.get(), new ClibanoAlloyingRecipeInput(this.storedMaterials), level, resourceKey)
                .map(RecipeHolder::value)
                .filter(recipe -> this.canAddToResultSlot(recipe.result()))
                .ifPresentOrElse(recipe -> {
                    ItemStack result = this.resultInventory.getStack();

                    this.resultProgress++;
                    this.resultDuration = recipe.duration();

                    if (this.resultProgress >= this.resultDuration) {
                        if (result.isEmpty()) {
                            this.resultInventory.setStack(recipe.result().create());
                        } else if (ItemStack.isSameItemSameComponents(result, recipe.result())) {
                            result.grow(1);
                            this.resultInventory.setStack(result);
                        }

                        recipe.requiredMaterials().stream()
                                .map(material -> new MoltenMaterial(material.type(), -material.amount()))
                                .forEach(material -> this.insertMaterial(level, material));

                        this.resultProgress = 0;
                    }
                }, () -> this.resultProgress = 0);
    }

    private void insertMaterial(ServerLevel level, MoltenMaterial material) {
        this.storedMaterials.insert(material);
        this.setChanged();

        this.smeltingLogic.updateAllRecipes(level, this.storedMaterials);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);

        this.smeltingLogic.serialize(output.child("smelting"));
        this.essenceInputInventory.serialize(output.child("essence_inputs"));
        this.resultInventory.serialize(output.child("result"));

        output.store("stored_materials", MaterialStorage.CODEC, this.storedMaterials);
        output.store("ectoplasm", EssenceStorage.codec(EssenceType.ECTOPLASM).codec(), this.essenceStorage);
        this.selectedSlotState.serialize(output);

        output.putInt("result_progress", this.resultProgress);
        output.putInt("result_duration", this.resultDuration);

        output.store("front_direction", Direction.CODEC, this.frontDirection);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);

        this.smeltingLogic.deserialize(input.childOrEmpty("smelting"));
        this.essenceInputInventory.deserialize(input.childOrEmpty("essence_inputs"));
        this.resultInventory.deserialize(input.childOrEmpty("result"));

        this.storedMaterials = input.read("stored_materials", MaterialStorage.CODEC).orElse(MaterialStorage.createEmpty());
        this.essenceStorage = input.read("ectoplasm", EssenceStorage.codec(EssenceType.ECTOPLASM).codec()).orElse(EssenceStorages.CLIBANO_ECTOPLASM_EMPTY);
        this.selectedSlotState.deserialize(input);

        this.resultProgress = input.getIntOr("result_progress", 0);
        this.resultDuration = input.getIntOr("result_duration", 0);

        input.read("front_direction", Direction.CODEC).ifPresent(direction -> this.frontDirection = direction);
    }

    public int getBurnDuration(ItemStack stack, ServerLevel level) {
        return ResolvableInt.getFromItem(stack, DataComponents.COOKING_FUEL, CookingFuel::burnTime, this.getLootContext(level, stack), 0);
    }

    public MaterialStorage getStoredMaterials() {
        return this.storedMaterials;
    }

    public SelectedSlotState getSelectedSlotState() {
        return this.selectedSlotState;
    }

    @Override
    public Component getDisplayName() {
        return NAME;
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new ClibanoMenu(containerId, playerInventory, this.smeltingLogic.getFuelInventory(), this.smeltingLogic.getInputInventory(), this.essenceInputInventory, this.resultInventory, this.containerData, ContainerLevelAccess.create(this.level, this.getBlockPos()), this.storedMaterials, this.selectedSlotState);
    }

    @Override
    public EssenceStorage getEssenceStorage() {
        return this.essenceStorage;
    }

    @Override
    public void setEssenceStorage(EssenceStorage storage) {
        this.essenceStorage = storage;

        this.setChanged();
    }

    @Override
    public @Nullable SlotAccess getSlot(int slot) {
        return switch (slot) {
            case 0 -> SlotAccess.of(this.smeltingLogic.getFuelInventory()::getStack, this.smeltingLogic.getFuelInventory()::setStack);
            case 1 -> this.slotAccessFor(this.smeltingLogic.getInputInventory(), 0);
            case 2 -> this.slotAccessFor(this.smeltingLogic.getInputInventory(), 1);
            case 3 -> this.slotAccessFor(this.essenceInputInventory, 0);
            case 4 -> SlotAccess.of(this.resultInventory::getStack, this.resultInventory::setStack);
            default -> null;
        };
    }

    private SlotAccess slotAccessFor(ItemStacksResourceHandler handler, int index) {
        return SlotAccess.of(
                () -> ItemUtil.getStack(handler, index),
                stack -> handler.set(index, ItemResource.of(stack), stack.getCount())
        );
    }

    protected LootContext getLootContext(ServerLevel level, ItemStack queriedStack) {
        return new LootContext.Builder(
                new LootParams.Builder(level)
                        .withParameter(LootContextParams.BLOCK_STATE, this.getBlockState())
                        .withParameter(LootContextParams.BLOCK_ENTITY, this)
                        .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(this.getBlockPos()))
                        .withParameter(LootContextParams.CONTAINER, this)
                        .withOptionalParameter(NeoForgeLootContextParams.QUERIED_STACK, queriedStack.isEmpty() ? null : queriedStack)
                        .create(LootContextParamSets.CONTAINER_PROCESS)
        )
                .create(Optional.empty());
    }
}
