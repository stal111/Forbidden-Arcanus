package com.stal111.forbidden_arcanus.common.inventory.clibano;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.ClibanoFireType;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.ClibanoMainBlockEntity;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MaterialStorage;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.SelectedSlotState;
import com.stal111.forbidden_arcanus.common.block.entity.transfer.FuelItemHandler;
import com.stal111.forbidden_arcanus.common.block.entity.transfer.ResultSlotItemHandler;
import com.stal111.forbidden_arcanus.core.init.ModBlocks;
import com.stal111.forbidden_arcanus.core.init.ModRecipeTypes;
import com.stal111.forbidden_arcanus.core.init.other.ModMenuTypes;
import com.stal111.forbidden_arcanus.util.compat.ItemResource;
import com.stal111.forbidden_arcanus.util.compat.ItemStacksResourceHandler;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

public class ClibanoMenu extends AbstractContainerMenu {

    public static final ResourceLocation FUEL_SLOT_BACKGROUND = ForbiddenArcanus.location("slot/clibano/fuel");
    public static final ResourceLocation ECTOPLASM_SLOT_BACKGROUND = ForbiddenArcanus.location("slot/clibano/ectoplasm");

    public static final int FUEL_SLOT = 0;
    public static final int RESULT_SLOT = 4;

    private final ContainerLevelAccess levelAccess;
    private final MaterialStorage materialStorage;
    private final SelectedSlotState selectedSlotState;
    private final ContainerData data;
    private final Level level;

    public ClibanoMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buffer) {
        this(containerId, playerInventory,
                new FuelItemHandler(stack -> ClibanoMainBlockEntity.getBurnDuration(stack) > 0, stack -> {}),
                new ItemStacksResourceHandler(2),
                new ItemStacksResourceHandler(1) {
                    @Override
                    public boolean isValid(int index, ItemResource resource) {
                        return ClibanoMainBlockEntity.isEctoplasmSource(resource.stack());
                    }
                },
                new ResultSlotItemHandler(),
                new SimpleContainerData(ClibanoMainBlockEntity.DATA_COUNT),
                ContainerLevelAccess.NULL,
                MaterialStorage.STREAM_CODEC.decode(buffer),
                SelectedSlotState.STREAM_CODEC.decode(buffer));
    }

    public ClibanoMenu(int containerId, Inventory playerInventory, FuelItemHandler fuel, ItemStacksResourceHandler input, ItemStacksResourceHandler ectoplasm,
                       ResultSlotItemHandler result, ContainerData data, ContainerLevelAccess levelAccess, MaterialStorage materialStorage, SelectedSlotState selectedSlotState) {
        super(ModMenuTypes.CLIBANO.get(), containerId);
        this.levelAccess = levelAccess;
        this.materialStorage = materialStorage;
        this.selectedSlotState = selectedSlotState;
        this.level = playerInventory.player.level();
        checkContainerDataCount(data, ClibanoMainBlockEntity.DATA_COUNT);
        this.data = data;
        this.addDataSlots(data);

        this.addSlot(new SlotItemHandler(fuel, 0, 80, 103));
        this.addSlot(new SlotItemHandler(input, 0, 71, 21));
        this.addSlot(new SlotItemHandler(input, 1, 89, 21));
        this.addSlot(new SlotItemHandler(ectoplasm, 0, 46, 62));
        this.addSlot(new SlotItemHandler(result, 0, 118, 81) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return false;
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                this.addSlot(new Slot(playerInventory, column + row * 9 + 9, 8 + column * 18, 139 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            this.addSlot(new Slot(playerInventory, column, 8 + column * 18, 197));
        }
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack result = stack.copy();
        if (index <= RESULT_SLOT) {
            if (!this.moveItemStackTo(stack, 5, 41, true)) {
                return ItemStack.EMPTY;
            }
            if (index == RESULT_SLOT) {
                slot.onQuickCraft(stack, result);
            }
        } else if (this.canMelt(stack)) {
            if (!this.moveItemStackTo(stack, 1, 3, false)) {
                return ItemStack.EMPTY;
            }
        } else if (ClibanoMainBlockEntity.getBurnDuration(stack) > 0) {
            if (!this.moveItemStackTo(stack, 0, 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (ClibanoMainBlockEntity.isEctoplasmSource(stack)) {
            if (!this.moveItemStackTo(stack, 3, 4, false)) {
                return ItemStack.EMPTY;
            }
        } else {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == result.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return result;
    }

    private boolean canMelt(ItemStack stack) {
        return this.level.getRecipeManager().getRecipeFor(ModRecipeTypes.CLIBANO_MELTING.get(), new SingleRecipeInput(stack), this.level).isPresent();
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return stillValid(this.levelAccess, player, ModBlocks.CLIBANO_MAIN_PART.get());
    }

    public MaterialStorage getStoredMaterials() {
        return this.materialStorage;
    }

    public SelectedSlotState getSelectedMaterialState() {
        return this.selectedSlotState;
    }

    public float getLitProgress() {
        int total = this.data.get(ClibanoMainBlockEntity.DATA_LIT_TOTAL_TIME);
        return total <= 0 ? 0.0F : Mth.clamp((float) this.data.get(ClibanoMainBlockEntity.DATA_LIT_TIME_REMAINING) / total, 0.0F, 1.0F);
    }

    public float getEctoplasmProgress() {
        return Mth.clamp((float) this.data.get(ClibanoMainBlockEntity.DATA_ECTOPLASM_TIME_REMAINING) / ClibanoMainBlockEntity.ECTOPLASM_DURATION, 0.0F, 1.0F);
    }

    public float getResultProgress() {
        int duration = this.data.get(ClibanoMainBlockEntity.DATA_RESULT_DURATION);
        return duration <= 0 ? 0.0F : Mth.clamp((float) this.data.get(ClibanoMainBlockEntity.DATA_RESULT_PROGRESS) / duration, 0.0F, 1.0F);
    }

    public int[] getCookingTimes() {
        return new int[]{this.data.get(ClibanoMainBlockEntity.DATA_COOKING_TIME_1), this.data.get(ClibanoMainBlockEntity.DATA_COOKING_TIME_2)};
    }

    public int[] getCookingTotalTimes() {
        return new int[]{this.data.get(ClibanoMainBlockEntity.DATA_COOKING_TOTAL_TIME_1), this.data.get(ClibanoMainBlockEntity.DATA_COOKING_TOTAL_TIME_2)};
    }

    public ClibanoFireType getFireType() {
        return ClibanoFireType.values()[Mth.clamp(this.data.get(ClibanoMainBlockEntity.DATA_FIRE_TYPE), 0, ClibanoFireType.values().length - 1)];
    }

    public int getEctoplasm() {
        return this.data.get(ClibanoMainBlockEntity.DATA_ECTOPLASM_AMOUNT);
    }
}
