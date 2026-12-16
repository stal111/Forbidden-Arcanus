package com.stal111.forbidden_arcanus.client.gui.components.inventory;

import com.stal111.forbidden_arcanus.common.inventory.LockableSlot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public class LockableSlotWidget extends SlotWidget {

    private final LockableSlot slot;

    public LockableSlotWidget(LockableSlot slot, Minecraft minecraft, int containerWidth, int leftPos, int topPos) {
        this(slot, minecraft, containerWidth, leftPos, topPos, defaultTooltip(minecraft));
    }

    public LockableSlotWidget(LockableSlot slot, Minecraft minecraft, int containerWidth, int leftPos, int topPos, TooltipProvider unlockedTooltipProvider) {
        super(slot, minecraft, containerWidth, leftPos, topPos, createTooltipProvider(slot, unlockedTooltipProvider));
        this.slot = slot;
    }

    private static TooltipProvider createTooltipProvider(LockableSlot lockableSlot, TooltipProvider unlockedTooltipProvider) {
        return new TooltipProvider() {
            @Override
            public Tooltip forFilledSlot(Slot slot, ItemStack contents) {
                return unlockedTooltipProvider.forFilledSlot(slot, contents);
            }

            @Override
            public @Nullable Tooltip forEmptySlot(Slot slot) {
                return unlockedTooltipProvider.forEmptySlot(slot);
            }

            @Override
            public @Nullable Tooltip forSlot(Slot slot) {
                if (lockableSlot.isLocked()) {
                    Component description = lockableSlot.getLockedDescription();
                    return description.getString().isEmpty() ? null : Tooltip.create(description);
                }

                return unlockedTooltipProvider.forSlot(slot);
            }
        };
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        if (!this.slot.isActive()) {
            return;
        }

        if (this.slot.isLocked()) {
            graphics.blitSprite(GuiPipeline.TEXTURED, LockableSlot.LOCKED_SLOT_SPRITE, this.getX() - 1, this.getY() - 1, 20, 20);
        } else {
            super.extractWidgetRenderState(graphics);
        }
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        return !this.slot.isLocked() && super.mouseScrolled(x, y, scrollX, scrollY);
    }

    @Override
    public void clickSlot(ContainerInput containerInput) {
        if (!this.slot.isLocked()) {
            super.clickSlot(containerInput);
        }
    }

    @Override
    protected Component createNarrationContents() {
        if (this.slot.isLocked()) {
            Component description = this.slot.getLockedDescription();

            if (!description.getString().isEmpty()) {
                return description;
            }
        }

        return super.createNarrationContents();
    }

    @Override
    protected @Nullable Component createNarrationUsage() {
        return this.slot.isLocked() ? null : super.createNarrationUsage();
    }
}
