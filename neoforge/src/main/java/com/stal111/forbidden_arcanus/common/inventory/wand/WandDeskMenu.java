package com.stal111.forbidden_arcanus.common.inventory.wand;

import com.stal111.forbidden_arcanus.common.block.entity.transfer.UnmodifiableSlotResourceHandler;
import com.stal111.forbidden_arcanus.common.item.MagicWandItem;
import com.stal111.forbidden_arcanus.common.item.wand.WandMaterial;
import com.stal111.forbidden_arcanus.common.item.wand.WandPartType;
import com.stal111.forbidden_arcanus.core.init.ModBlocks;
import com.stal111.forbidden_arcanus.core.init.ModDataComponents;
import com.stal111.forbidden_arcanus.core.init.other.ModMenuTypes;
import com.stal111.forbidden_arcanus.core.registry.FARegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public class WandDeskMenu extends AbstractContainerMenu {

    private final ContainerLevelAccess levelAccess;
    private final UnmodifiableSlotResourceHandler wandHandler;
    private final Container inputs;
    private final Level level;

    public WandDeskMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buffer) {
        this(containerId, inventory, ContainerLevelAccess.NULL, new UnmodifiableSlotResourceHandler(true));
    }

    public WandDeskMenu(int containerId, Inventory inventory, ContainerLevelAccess levelAccess, UnmodifiableSlotResourceHandler wandHandler) {
        super(ModMenuTypes.WAND_DESK.get(), containerId);
        this.levelAccess = levelAccess;
        this.wandHandler = wandHandler;
        this.level = inventory.player.level();
        this.inputs = new SimpleContainer(3) {
            @Override
            public int getMaxStackSize() {
                return 1;
            }

            @Override
            public boolean canPlaceItem(int slot, @NotNull ItemStack stack) {
                Optional<WandMaterial> material = WandDeskMenu.this.material(stack);
                return switch (slot) {
                    case 0 -> material.filter(m -> m.wandPart() == WandPartType.POMMEL).isPresent();
                    case 1 -> material.filter(m -> m.wandPart() == WandPartType.TRANSITION).isPresent();
                    case 2 -> stack.getItem() instanceof MagicWandItem && !stack.has(ModDataComponents.POMMEL_MATERIAL) && !stack.has(ModDataComponents.TRANSITION_MATERIAL);
                    default -> false;
                };
            }
        };
        this.addSlot(new SlotItemHandler(wandHandler, 0, 80, 66) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return false;
            }
        });
        this.addSlot(new InputSlot(this.inputs, 0, 44, 44, Component.translatable("container.forbidden_arcanus.wand_desk.slot.pommel")));
        this.addSlot(new InputSlot(this.inputs, 1, 116, 44, Component.translatable("container.forbidden_arcanus.wand_desk.slot.transition")));
        this.addSlot(new InputSlot(this.inputs, 2, 80, 107, Component.translatable("container.forbidden_arcanus.wand_desk.slot.base")));
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                this.addSlot(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, 149 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            this.addSlot(new Slot(inventory, column, 8 + column * 18, 207));
        }
    }

    public Optional<WandMaterial> material(ItemStack stack) {
        ResourceKey<WandMaterial> key = stack.get(ModDataComponents.PROVIDES_WAND_MATERIAL);
        if (key == null) {
            return Optional.empty();
        }
        return this.level.registryAccess().registry(FARegistries.WAND_MATERIAL).flatMap(registry -> registry.getOptional(key));
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index <= 3) {
            if (!this.moveItemStackTo(stack, 4, 40, true)) {
                return ItemStack.EMPTY;
            }
        } else if (this.inputs.canPlaceItem(0, stack)) {
            if (!this.moveItemStackTo(stack, 1, 2, false)) {
                return ItemStack.EMPTY;
            }
        } else if (this.inputs.canPlaceItem(1, stack)) {
            if (!this.moveItemStackTo(stack, 2, 3, false)) {
                return ItemStack.EMPTY;
            }
        } else if (this.inputs.canPlaceItem(2, stack)) {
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
        if (stack.getCount() == copy.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return copy;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return stillValid(this.levelAccess, player, ModBlocks.WAND_DESK.get());
    }

    @Override
    public void removed(@NotNull Player player) {
        super.removed(player);
        this.levelAccess.execute((level, pos) -> this.clearContainer(player, this.inputs));
    }

    public boolean canCraftWand() {
        return !this.inputs.isEmpty();
    }

    public void craftWand() {
        ResourceKey<WandMaterial> pommel = this.inputs.getItem(0).get(ModDataComponents.PROVIDES_WAND_MATERIAL);
        ResourceKey<WandMaterial> transition = this.inputs.getItem(1).get(ModDataComponents.PROVIDES_WAND_MATERIAL);
        ItemStack base = this.inputs.getItem(2);
        ItemStack wand = this.wandHandler.getStack();
        if (!base.isEmpty()) {
            wand = wand.isEmpty() ? base.copyWithCount(1) : wand.transmuteCopy(base.getItem(), 1);
        }
        if (wand.isEmpty()) {
            return;
        }
        if (pommel != null) {
            wand.set(ModDataComponents.POMMEL_MATERIAL, pommel);
        }
        if (transition != null) {
            wand.set(ModDataComponents.TRANSITION_MATERIAL, transition);
        }
        this.wandHandler.setStack(wand);
        this.inputs.clearContent();
    }

    public static class InputSlot extends Slot {

        private final Component onboardingTooltip;

        public InputSlot(Container container, int index, int x, int y, Component onboardingTooltip) {
            super(container, index, x, y);
            this.onboardingTooltip = onboardingTooltip;
        }

        @Override
        public boolean mayPlace(@NotNull ItemStack stack) {
            return this.container.canPlaceItem(this.getContainerSlot(), stack);
        }

        public Component getOnboardingTooltip() {
            return this.onboardingTooltip;
        }
    }
}
