package com.stal111.forbidden_arcanus.client.gui.screen;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.client.gui.components.EssenceBar;
import com.stal111.forbidden_arcanus.client.gui.components.EssenceBarType;
import com.stal111.forbidden_arcanus.client.gui.components.inventory.LockableSlotWidget;
import com.stal111.forbidden_arcanus.common.essence.EssenceType;
import com.stal111.forbidden_arcanus.common.inventory.HephaestusForgeMenu;
import com.stal111.forbidden_arcanus.common.inventory.LockableSlot;
import com.stal111.forbidden_arcanus.common.item.enhancer.EnhancerHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Hephaestus Forge Screen
 * Forbidden Arcanus - com.stal111.forbidden_arcanus.client.gui.screen.HephaestusForgeScreen
 *
 * @author stal111
 * @since 2021-06-28
 */
public class HephaestusForgeScreen extends AbstractContainerScreen<HephaestusForgeMenu> {

    public static final Identifier TEXTURES = ForbiddenArcanus.identifier("textures/gui/container/hephaestus_forge.png");

    public static final Tooltip ENHANCER_SLOT_TOOLTIP = Tooltip.create(Component.translatable("container.forbidden_arcanus.hephaestus_forge.slot.enhancer"));
    public static final Tooltip DUPLICATE_ENHANCER_TOOLTIP = Tooltip.create(Component.translatable("container.forbidden_arcanus.slot.duplicate_enhancer").withStyle(ChatFormatting.RED));

    public HephaestusForgeScreen(HephaestusForgeMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.titleLabelY -= 2;
        this.inventoryLabelY += 2;
    }

    @Override
    protected void init() {
        super.init();

        this.addRenderableWidget(new EssenceBar(this.getLeftPos() + 11, this.getTopPos() + 22, EssenceBarType.HEPHAESTUS_FORGE_AUREAL, () -> this.menu.getEssenceStorage(EssenceType.AUREAL)));
        this.addRenderableWidget(new EssenceBar(this.getLeftPos() + 23, this.getTopPos() + 22, EssenceBarType.HEPHAESTUS_FORGE_ECTOPLASM, () ->  this.menu.getEssenceStorage(EssenceType.ECTOPLASM)));
        this.addRenderableWidget(new EssenceBar(this.getLeftPos() + 147, this.getTopPos() + 22, EssenceBarType.HEPHAESTUS_FORGE_BLOOD, () ->  this.menu.getEssenceStorage(EssenceType.BLOOD)));
        this.addRenderableWidget(new EssenceBar(this.getLeftPos() + 159, this.getTopPos() + 22, EssenceBarType.HEPHAESTUS_FORGE_EXPERIENCE, () ->  this.menu.getEssenceStorage(EssenceType.EXPERIENCE)));
    }

    @Override
    protected void updateSlotWidgets() {
        List<SlotWidget> widgets = new ArrayList<>();

        for (Slot slot : this.menu.slots) {
            if (slot instanceof LockableSlot lockableSlot) {
                widgets.add(new LockableSlotWidget(lockableSlot, this.minecraft, this.imageWidth, this.leftPos, this.topPos, SlotWidget.defaultTooltipWithCustomEmpty(this.minecraft, this::createEnhancerSlotTooltip)));
            } else {
                widgets.add(new SlotWidget(slot, this.minecraft, this.imageWidth, this.leftPos, this.topPos, SlotWidget.defaultTooltip(this.minecraft)));
            }
        }

        this.setSlotWidgets(widgets);
    }

    private Tooltip createEnhancerSlotTooltip(Slot slot) {
        ItemStack carried = this.menu.getCarried();

        if (EnhancerHelper.getEnhancer(carried).isPresent() && !slot.mayPlace(carried)) {
            return DUPLICATE_ENHANCER_TOOLTIP;
        }

        return ENHANCER_SLOT_TOOLTIP;
    }

    @Override
    public void extractBackground(@NonNull GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);

        graphics.blit(GuiPipeline.TEXTURED, TEXTURES, this.getLeftPos(), this.getTopPos(), 0, 0, this.getImageWidth(), this.getImageHeight(), 256, 256);

        graphics.blit(GuiPipeline.TEXTURED, TEXTURES, this.getLeftPos() - 26, this.getTopPos() + 16, 176, 61, 29, 51, 256, 256);
        graphics.blit(GuiPipeline.TEXTURED, TEXTURES, this.getLeftPos() + 172, this.getTopPos() + 16, 206, 61, 29, 51, 256, 256);
    }
}
