package com.stal111.forbidden_arcanus.common.block.entity.clibano;

import com.stal111.forbidden_arcanus.common.block.clibano.AbstractClibanoFrameBlock;
import com.stal111.forbidden_arcanus.common.block.clibano.ClibanoMainPartBlock;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MaterialStorage;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MoltenMaterial;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.SelectedSlotState;
import com.stal111.forbidden_arcanus.common.block.entity.transfer.EnhancerResourceHandler;
import com.stal111.forbidden_arcanus.common.block.entity.transfer.EssenceInputResourceHandler;
import com.stal111.forbidden_arcanus.common.essence.EssenceType;
import com.stal111.forbidden_arcanus.common.essence.storage.EssenceStorage;
import com.stal111.forbidden_arcanus.common.essence.storage.EssenceStorages;
import com.stal111.forbidden_arcanus.common.essence.storage.SingleEssenceAccess;
import com.stal111.forbidden_arcanus.common.inventory.ClibanoMenu;
import com.stal111.forbidden_arcanus.core.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.item.component.CookingFuel;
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

    public static final int DATA_LIT_TIME_REMAINING = 0;
    public static final int DATA_LIT_TOTAL_TIME = 1;
    public static final int DATA_COOKING_TIME_1 = 2;
    public static final int DATA_COOKING_TIME_2 = 3;
    public static final int DATA_COOKING_TOTAL_TIME_1 = 4;
    public static final int DATA_COOKING_TOTAL_TIME_2 = 5;
    public static final int DATA_ECTOPLASM_AMOUNT = 6;
    public static final int DATA_ECTOPLASM_TIME_REMAINING = 7;
    public static final int DATA_ECTOPLASM_DURATION = 8;
    public static final int DATA_RESULT_PROGRESS = 9;
    public static final int DATA_RESULT_DURATION = 10;
    public static final int DATA_FIRE_TYPE = 11;

    public static final int DATA_COUNT = 12;

    private static final Component NAME = Component.translatable("container.forbidden_arcanus.clibano");

    private final ClibanoSmeltingLogic smeltingLogic = new ClibanoSmeltingLogic(this::getLevel, this::getStoredMaterials, this::getEnhancerInventory, this::setChanged);
    private final ClibanoCastingLogic castingLogic = new ClibanoCastingLogic(this::setChanged, this::getEnhancerInventory);

    private final EssenceInputResourceHandler essenceInputInventory = new EssenceInputResourceHandler(EssenceType.ECTOPLASM);
    private final EnhancerResourceHandler enhancerInventory = new EnhancerResourceHandler(2, this::setChanged) {
        @Override
        protected void onContentsChanged(int index, ItemStack previousContents) {
            super.onContentsChanged(index, previousContents);
            ClibanoMainBlockEntity.this.onEnhancerChange(index, previousContents);
        }
    };

    private MaterialStorage storedMaterials = MaterialStorage.createEmpty();
    private EssenceStorage essenceStorage = EssenceStorages.CLIBANO_ECTOPLASM_EMPTY;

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
                case DATA_ECTOPLASM_DURATION -> blockEntity.smeltingLogic.getEctoplasmDuration();
                case DATA_RESULT_PROGRESS -> blockEntity.castingLogic.getProgress();
                case DATA_RESULT_DURATION -> blockEntity.castingLogic.getDuration();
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
                case DATA_ECTOPLASM_DURATION -> blockEntity.smeltingLogic.setEctoplasmDuration(value);
                case DATA_RESULT_PROGRESS -> blockEntity.castingLogic.setProgress(value);
                case DATA_RESULT_DURATION -> blockEntity.castingLogic.setDuration(value);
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
    public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
        MaterialStorage.STREAM_CODEC.encode(buffer, this.getStoredMaterials());
        SelectedSlotState.STREAM_CODEC.encode(buffer, this.getSelectedSlotState());
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);

        if (this.level != null) {
            this.smeltingLogic.dropContents(this.level, pos);
            this.castingLogic.dropContents(this.level, pos);
            Containers.dropContents(this.level, pos, this.essenceInputInventory.copyToList());
            Containers.dropContents(this.level, pos, this.enhancerInventory.copyToList());
            ClibanoMainPartBlock.dismantle(this.level, pos);
        }
    }

    public static void serverTick(ServerLevel level, BlockPos pos, BlockState state, ClibanoMainBlockEntity blockEntity) {
        blockEntity.essenceInputInventory.tick(blockEntity);

        ClibanoSmeltingLogic.TickResult smeltingResult = blockEntity.smeltingLogic.tick(
                level,
                pos,
                blockEntity.storedMaterials,
                blockEntity,
                fuel -> blockEntity.getBurnDuration(fuel, level),
                material -> blockEntity.insertMaterial(level, material)
        );
        boolean castingChanged = blockEntity.castingLogic.tick(
                level,
                blockEntity.storedMaterials,
                material -> blockEntity.insertMaterial(level, material)
        );

        if (smeltingResult.appearanceChanged()) {
            blockEntity.updateAppearance(level);
        }

        if (smeltingResult.changed() || castingChanged) {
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

    private void onEnhancerChange(int index, ItemStack oldStack) {
        ItemStack stack = ItemUtil.getStack(this.enhancerInventory, index);

        if (!ItemStack.isSameItemSameComponents(stack, oldStack) && this.level instanceof ServerLevel serverLevel) {
            smeltingLogic.updateAllRecipes(serverLevel, storedMaterials);
        }

        setChanged();
    }

    public void setFrontDirection(Direction direction) {
        this.frontDirection = direction;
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
        this.castingLogic.serialize(output.child("casting"));
        this.essenceInputInventory.serialize(output.child("essence_inputs"));
        this.enhancerInventory.serialize(output.child("enhancers"));

        output.store("stored_materials", MaterialStorage.CODEC, this.storedMaterials);
        output.store("ectoplasm", EssenceStorage.codec(EssenceType.ECTOPLASM).codec(), this.essenceStorage);
        output.store("front_direction", Direction.CODEC, this.frontDirection);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);

        this.smeltingLogic.deserialize(input.childOrEmpty("smelting"));
        this.castingLogic.deserialize(input.childOrEmpty("casting"));
        this.essenceInputInventory.deserialize(input.childOrEmpty("essence_inputs"));
        this.enhancerInventory.deserialize(input.childOrEmpty("enhancers"));

        this.storedMaterials = input.read("stored_materials", MaterialStorage.CODEC).orElse(MaterialStorage.createEmpty());
        this.essenceStorage = input.read("ectoplasm", EssenceStorage.codec(EssenceType.ECTOPLASM).codec()).orElse(EssenceStorages.CLIBANO_ECTOPLASM_EMPTY);
        input.read("front_direction", Direction.CODEC).ifPresent(direction -> this.frontDirection = direction);
    }

    public int getBurnDuration(ItemStack stack, ServerLevel level) {
        return ResolvableInt.getFromItem(stack, DataComponents.COOKING_FUEL, CookingFuel::burnTime, this.getLootContext(level, stack), 0);
    }

    public MaterialStorage getStoredMaterials() {
        return this.storedMaterials;
    }

    public SelectedSlotState getSelectedSlotState() {
        return this.castingLogic.getSelectedSlotState();
    }

    @Override
    public Component getDisplayName() {
        return NAME;
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new ClibanoMenu(containerId, playerInventory, this.smeltingLogic.getFuelInventory(), this.smeltingLogic.getInputInventory(), this.essenceInputInventory, this.enhancerInventory, this.castingLogic.getResultInventory(), this.containerData, ContainerLevelAccess.create(this.level, this.getBlockPos()), this.storedMaterials, this.castingLogic.getSelectedSlotState());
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

    public EnhancerResourceHandler getEnhancerInventory() {
        return this.enhancerInventory;
    }

    @Override
    public @Nullable SlotAccess getSlot(int slot) {
        return switch (slot) {
            case 0 -> SlotAccess.of(this.smeltingLogic.getFuelInventory()::getStack, this.smeltingLogic.getFuelInventory()::setStack);
            case 1 -> this.slotAccessFor(this.smeltingLogic.getInputInventory(), 0);
            case 2 -> this.slotAccessFor(this.smeltingLogic.getInputInventory(), 1);
            case 3 -> this.slotAccessFor(this.essenceInputInventory, 0);
            case 4 -> SlotAccess.of(this.castingLogic.getResultInventory()::getStack, this.castingLogic.getResultInventory()::setStack);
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
