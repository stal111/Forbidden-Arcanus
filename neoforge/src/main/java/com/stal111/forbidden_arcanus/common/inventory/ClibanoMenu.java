package com.stal111.forbidden_arcanus.common.inventory;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.ClibanoFireType;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.ClibanoMainBlockEntity;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MaterialStorage;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.SelectedSlotState;
import com.stal111.forbidden_arcanus.common.block.entity.transfer.EnhancerResourceHandler;
import com.stal111.forbidden_arcanus.common.block.entity.transfer.EssenceInputResourceHandler;
import com.stal111.forbidden_arcanus.common.block.entity.transfer.FuelItemHandler;
import com.stal111.forbidden_arcanus.common.block.entity.transfer.ResultSlotItemHandler;
import com.stal111.forbidden_arcanus.common.essence.EssenceType;
import com.stal111.forbidden_arcanus.common.essence.source.EssenceSource;
import com.stal111.forbidden_arcanus.common.essence.storage.EssenceStorage;
import com.stal111.forbidden_arcanus.common.essence.storage.EssenceStorages;
import com.stal111.forbidden_arcanus.common.item.crafting.FARecipePropertySets;
import com.stal111.forbidden_arcanus.common.item.enhancer.EnhancerDefinition;
import com.stal111.forbidden_arcanus.common.item.enhancer.EnhancerHelper;
import com.stal111.forbidden_arcanus.common.network.clientbound.SyncClibanoMaterialsPayload;
import com.stal111.forbidden_arcanus.core.init.ModBlocks;
import com.stal111.forbidden_arcanus.core.init.other.ModMenuTypes;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;
import org.jspecify.annotations.Nullable;

public class ClibanoMenu extends AbstractContainerMenu {

    public static final Identifier FUEL_SLOT_BACKGROUND = ForbiddenArcanus.identifier("slot/clibano/fuel");
    public static final Identifier ECTOPLASM_SLOT_BACKGROUND = ForbiddenArcanus.identifier("slot/clibano/ectoplasm");

    private static final int FUEL_SLOT = 0;
    private static final int INPUT_SLOT_START = 1;
    private static final int INPUT_SLOT_END = 3;
    private static final int ECTOPLASM_SLOT = 3;
    private static final int RESULT_SLOT = 4;
    private static final int ENHANCER_SLOT_START = 5;
    private static final int ENHANCER_SLOT_END = 7;
    private static final int INV_SLOT_START = 7;
    private static final int HOTBAR_SLOT_START = 34;
    private static final int INV_SLOT_END = 43;

    private final ContainerLevelAccess levelAccess;
    private final @Nullable ServerPlayer serverPlayer;
    private final MaterialStorage materialStorage;
    private final SelectedSlotState selectedSlotState;
    private final EnhancerResourceHandler enhancerInventory;
    private final RecipePropertySet acceptedInputs;

    private final ContainerData data;
    private int lastSyncedMaterialRevision;

    public ClibanoMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buffer) {
        this(containerId, playerInventory, new FuelItemHandler(), new ItemStacksResourceHandler(2), new EssenceInputResourceHandler(EssenceType.ECTOPLASM), new EnhancerResourceHandler(2), new ResultSlotItemHandler(), new SimpleContainerData(ClibanoMainBlockEntity.DATA_COUNT), ContainerLevelAccess.NULL, MaterialStorage.STREAM_CODEC.decode(buffer), SelectedSlotState.STREAM_CODEC.decode(buffer));
    }

    public ClibanoMenu(int containerId, Inventory playerInventory, FuelItemHandler fuelHandler, ItemStacksResourceHandler inputInventory, ItemStacksResourceHandler essenceInputInventory, EnhancerResourceHandler enhancerInventory, ResultSlotItemHandler resultInventory, ContainerData data, ContainerLevelAccess levelAccess, MaterialStorage materialStorage, SelectedSlotState selectedSlotState) {
        super(ModMenuTypes.CLIBANO.get(), containerId);
        this.levelAccess = levelAccess;
        this.serverPlayer = playerInventory.player instanceof ServerPlayer player ? player : null;
        this.materialStorage = materialStorage;
        this.lastSyncedMaterialRevision = materialStorage.getRevision();
        this.selectedSlotState = selectedSlotState;
        this.enhancerInventory = enhancerInventory;
        this.acceptedInputs = playerInventory.player.level().recipeAccess().propertySet(FARecipePropertySets.CLIBANO_MELTING_INPUT);

        checkContainerDataCount(data, ClibanoMainBlockEntity.DATA_COUNT);
        this.data = data;

        this.addDataSlots(data);

        this.addSlot(new ResourceHandlerSlot(fuelHandler, fuelHandler::set, 0, 80, 103, Slot.Section.FUEL).setBackground(FUEL_SLOT_BACKGROUND));
        this.addSlot(new ResourceHandlerSlot(inputInventory, inputInventory::set, 0, 71, 21, Slot.Section.INPUT));
        this.addSlot(new ResourceHandlerSlot(inputInventory, inputInventory::set, 1, 89, 21, Slot.Section.INPUT));
        this.addSlot(new ResourceHandlerSlot(essenceInputInventory, essenceInputInventory::set, 0, 46, 62, Slot.Section.INPUT).setBackground(ECTOPLASM_SLOT_BACKGROUND));
        this.addSlot(new ResourceHandlerSlot(resultInventory, resultInventory::set, 0, 118, 81, Slot.Section.RESULT));

        this.addSlot(new ResourceHandlerSlot(enhancerInventory, enhancerInventory::set, 0, 8, 62, Slot.Section.INPUT));
        this.addSlot(new ResourceHandlerSlot(enhancerInventory, enhancerInventory::set, 1, 152, 62, Slot.Section.INPUT));

        this.addStandardInventorySlots(playerInventory, 8, 139);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);

        if (!slot.hasItem()) {
            return result;
        }

        ItemStack stack = slot.getItem();
        result = stack.copy();

        if (index < INV_SLOT_START) {
            if (!this.moveItemStackTo(stack, INV_SLOT_START, INV_SLOT_END, true)) {
                return ItemStack.EMPTY;
            }

            if (index == RESULT_SLOT) {
                slot.onQuickCraft(stack, result);
            }
        } else if (this.canSmelt(stack)) {
            if (!this.moveItemStackTo(stack, INPUT_SLOT_START, INPUT_SLOT_END, false)) {
                return ItemStack.EMPTY;
            }
        } else if (EnhancerHelper.isEnhancer(stack)) {
            if (!this.moveItemStackTo(stack, ENHANCER_SLOT_START, ENHANCER_SLOT_END, false)) {
                return ItemStack.EMPTY;
            }
        } else if (this.isFuel(stack)) {
            if (!this.moveItemStackTo(stack, FUEL_SLOT, FUEL_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (this.isEctoplasm(stack)) {
            if (!this.moveItemStackTo(stack, ECTOPLASM_SLOT, ECTOPLASM_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (index < HOTBAR_SLOT_START) {
            if (!this.moveItemStackTo(stack, HOTBAR_SLOT_START, INV_SLOT_END, false)) {
                return ItemStack.EMPTY;
            }
        } else if (index < INV_SLOT_END && !this.moveItemStackTo(stack, INV_SLOT_START, HOTBAR_SLOT_START, false)) {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }

        if (stack.getCount() == result.getCount()) {
            return ItemStack.EMPTY;
        }

        slot.onTake(player, stack);

        return result;
    }

    private boolean canSmelt(ItemStack stack) {
        return this.acceptedInputs.test(stack);
    }

    private boolean isFuel(ItemStack itemStack) {
        return itemStack.has(DataComponents.COOKING_FUEL);
    }

    private boolean isEctoplasm(ItemStack itemStack) {
        return EssenceSource.findValidSource(itemStack, EssenceType.ECTOPLASM).isPresent();
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.levelAccess, player, ModBlocks.CLIBANO_MAIN_PART.get());
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();

        if (this.serverPlayer != null && this.materialStorage.getRevision() != this.lastSyncedMaterialRevision) {
            this.syncMaterials();
        }
    }

    @Override
    public void sendAllDataToRemote() {
        super.sendAllDataToRemote();

        if (this.serverPlayer != null) {
            this.syncMaterials();
        }
    }

    private void syncMaterials() {
        this.lastSyncedMaterialRevision = this.materialStorage.getRevision();
        PacketDistributor.sendToPlayer(this.serverPlayer, new SyncClibanoMaterialsPayload(this.containerId, this.materialStorage));
    }

    public boolean isEnhancerSlot(Slot slot) {
        return slot.index >= ENHANCER_SLOT_START && slot.index < ENHANCER_SLOT_END;
    }

    public MaterialStorage getStoredMaterials() {
        return this.materialStorage;
    }

    public SelectedSlotState getSelectedMaterialState() {
        return this.selectedSlotState;
    }

    public float getLitProgress() {
        int litTotalTime = this.data.get(ClibanoMainBlockEntity.DATA_LIT_TOTAL_TIME);

        if (litTotalTime <= 0) {
            return 0.0F;
        }

        return Math.clamp((float) this.data.get(ClibanoMainBlockEntity.DATA_LIT_TIME_REMAINING) / litTotalTime, 0.0F, 1.0F);
    }

    public float getEctoplasmProgress() {
        int ectoplasmDuration = this.data.get(ClibanoMainBlockEntity.DATA_ECTOPLASM_DURATION);

        if (ectoplasmDuration <= 0) {
            return 0.0F;
        }

        return Math.clamp((float) this.data.get(ClibanoMainBlockEntity.DATA_ECTOPLASM_TIME_REMAINING) / ectoplasmDuration, 0.0F, 1.0F);
    }

    public float getResultProgress() {
        int resultDuration = this.data.get(ClibanoMainBlockEntity.DATA_RESULT_DURATION);
        if (resultDuration <= 0) {
            return 0.0F;
        }
        return Math.clamp((float) this.data.get(ClibanoMainBlockEntity.DATA_RESULT_PROGRESS) / resultDuration, 0.0F, 1.0F);
    }

    public float getCookingProgress(int slot) {
        int cookingTime = this.data.get(slot == 0 ? ClibanoMainBlockEntity.DATA_COOKING_TIME_1 : ClibanoMainBlockEntity.DATA_COOKING_TIME_2);
        int totalTime = this.data.get(slot == 0 ? ClibanoMainBlockEntity.DATA_COOKING_TOTAL_TIME_1 : ClibanoMainBlockEntity.DATA_COOKING_TOTAL_TIME_2);

        if (totalTime <= 0) {
            return 0.0F;
        }

        return Math.clamp((float) cookingTime / totalTime, 0.0F, 1.0F);
    }

    public ClibanoFireType getFireType() {
        return ClibanoFireType.values()[this.data.get(ClibanoMainBlockEntity.DATA_FIRE_TYPE)];
    }

    public EssenceStorage getEssenceStorage() {
        return EssenceStorages.CLIBANO_ECTOPLASM_EMPTY.setAmount(this.data.get(ClibanoMainBlockEntity.DATA_ECTOPLASM_AMOUNT));
    }

    public HolderSet<EnhancerDefinition> getEnhancers() {
        return this.enhancerInventory.getEnhancers();
    }
}
