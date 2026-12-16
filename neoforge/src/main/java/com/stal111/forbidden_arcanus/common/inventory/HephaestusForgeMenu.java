package com.stal111.forbidden_arcanus.common.inventory;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.common.block.entity.forge.HephaestusForgeTier;
import com.stal111.forbidden_arcanus.common.block.entity.transfer.EnhancerResourceHandler;
import com.stal111.forbidden_arcanus.common.block.entity.transfer.EssenceInputResourceHandler;
import com.stal111.forbidden_arcanus.common.block.entity.transfer.SingleSlotResourceHandler;
import com.stal111.forbidden_arcanus.common.essence.EssenceType;
import com.stal111.forbidden_arcanus.common.essence.source.EssenceSource;
import com.stal111.forbidden_arcanus.common.essence.storage.EssenceStorage;
import com.stal111.forbidden_arcanus.common.item.enhancer.EnhancerHelper;
import com.stal111.forbidden_arcanus.core.init.ModBlocks;
import com.stal111.forbidden_arcanus.core.init.other.ModMenuTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;

import javax.annotation.Nonnull;

/**
 * Hephaestus Forge Menu <br>
 * Forbidden Arcanus - com.stal111.forbidden_arcanus.common.inventory.HephaestusForgeMenu
 *
 * @author stal111
 * @since 2021-06-28
 */
public class HephaestusForgeMenu extends AbstractContainerMenu {

    public static final String UNLOCKED_AT_KEY = Util.makeDescriptionId("block", ForbiddenArcanus.identifier("hephaestus_forge.slot_unlocked_at"));

    private final ContainerData hephaestusForgeData;
    private final ContainerLevelAccess levelAccess;

    public HephaestusForgeMenu(int id, Inventory inventory) {
        this(id, new SingleSlotResourceHandler(true), new EnhancerResourceHandler(4), new EssenceInputResourceHandler(EssenceType.values()), new SimpleContainerData(5), ContainerLevelAccess.NULL, inventory);
    }

    public HephaestusForgeMenu(int id, SingleSlotResourceHandler mainSlotInventory, EnhancerResourceHandler enhancerInventory, EssenceInputResourceHandler essenceInputInventory, ContainerData containerData, ContainerLevelAccess levelAccess, Inventory inventory) {
        super(ModMenuTypes.HEPHAESTUS_FORGE.get(), id);
        this.levelAccess = levelAccess;
        this.hephaestusForgeData = containerData;

        checkContainerDataCount(this.hephaestusForgeData, 5);
        this.addDataSlots(this.hephaestusForgeData);

        // Hephaestus Forge Slots
        this.addEnhancerSlot(enhancerInventory, 0, 36, 24, 1);
        this.addEnhancerSlot(enhancerInventory, 1, 36, 46, 2);
        this.addEnhancerSlot(enhancerInventory, 2, 124, 24, 3);
        this.addEnhancerSlot(enhancerInventory, 3, 124, 46, 4);

        // Main Slot
        this.addSlot(new ResourceHandlerSlot(mainSlotInventory, mainSlotInventory::set, 0, 80, 24, Slot.Section.CONTAINER));

        // Input Slots
        this.addSlot(new ResourceHandlerSlot(essenceInputInventory, essenceInputInventory::set, 0, 8 - 26, 25, Slot.Section.INPUT));
        this.addSlot(new ResourceHandlerSlot(essenceInputInventory, essenceInputInventory::set, 1, 8 - 26, 43, Slot.Section.INPUT));
        this.addSlot(new ResourceHandlerSlot(essenceInputInventory, essenceInputInventory::set, 2, 176 + 2, 25, Slot.Section.INPUT));
        this.addSlot(new ResourceHandlerSlot(essenceInputInventory, essenceInputInventory::set, 3, 176 + 2, 43, Slot.Section.INPUT));

        this.addStandardInventorySlots(inventory, 8, 84);
    }

    private void addEnhancerSlot(ItemStacksResourceHandler handler, int index, int x, int y, int requiredLevel) {
        this.addSlot(new LockableSlot(
                new ResourceHandlerSlot(handler, handler::set, index, x, y, Slot.Section.CONTAINER),
                () -> this.getTier().getAsInt() < requiredLevel,
                Component.translatable(UNLOCKED_AT_KEY, requiredLevel)
        ));
    }

    private static final int ENHANCER_SLOT_START = 0;
    private static final int ENHANCER_SLOT_COUNT = 4;
    private static final int MAIN_SLOT = 4;
    private static final int ESSENCE_INPUT_START = 5;
    private static final int ESSENCE_INPUT_END = 9;
    private static final int INV_SLOT_START = 9;
    private static final int INV_SLOT_END = 36;
    private static final int HOTBAR_SLOT_START = 36;
    private static final int HOTBAR_SLOT_END = 45;

    @Nonnull
    @Override
    public ItemStack quickMoveStack(@Nonnull Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);

        if (!slot.hasItem()) {
            return result;
        }

        ItemStack stack = slot.getItem();
        result = stack.copy();

        if (index < ESSENCE_INPUT_END) {
            if (!this.moveItemStackTo(stack, INV_SLOT_START, HOTBAR_SLOT_END, true)) {
                return ItemStack.EMPTY;
            }

            if (index <= MAIN_SLOT) {
                slot.onQuickCraft(stack, result);
            }
        } else {
            int essenceSlot = this.findEssenceInputSlot(stack);

            if (essenceSlot != -1) {
                if (!this.moveItemStackTo(stack, essenceSlot, essenceSlot + 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (EnhancerHelper.getEnhancer(stack).isPresent()) {
                int unlockedEnhancerSlots = Math.min(this.getTier().getAsInt(), ENHANCER_SLOT_COUNT);

                if (!this.moveItemStackTo(stack, ENHANCER_SLOT_START, unlockedEnhancerSlots, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.getSlot(MAIN_SLOT).hasItem()) {
                if (!this.moveItemStackTo(stack, MAIN_SLOT, MAIN_SLOT + 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (index < INV_SLOT_END) {
                if (!this.moveItemStackTo(stack, HOTBAR_SLOT_START, HOTBAR_SLOT_END, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (index < HOTBAR_SLOT_END && !this.moveItemStackTo(stack, INV_SLOT_START, INV_SLOT_END, false)) {
                return ItemStack.EMPTY;
            }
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

    private int findEssenceInputSlot(ItemStack stack) {
        EssenceType[] types = EssenceType.values();
        for (int i = 0; i < types.length; i++) {
            if (this.canInput(types[i], stack)) {
                return ESSENCE_INPUT_START + i;
            }
        }
        return -1;
    }

    public boolean canInput(EssenceType type, ItemStack stack) {
        return EssenceSource.findValidSource(stack, type).isPresent();
    }

    @Override
    public boolean stillValid(@Nonnull Player player) {
        return stillValid(this.levelAccess, player, ModBlocks.HEPHAESTUS_FORGE.get());
    }

    public HephaestusForgeTier getTier() {
        return HephaestusForgeTier.values()[this.hephaestusForgeData.get(4)];
    }

    public EssenceStorage getEssenceStorage(EssenceType essenceType) {
        return new EssenceStorage(essenceType, this.hephaestusForgeData.get(essenceType.ordinal()), this.getTier().getMaxAmount(essenceType));
    }
}
