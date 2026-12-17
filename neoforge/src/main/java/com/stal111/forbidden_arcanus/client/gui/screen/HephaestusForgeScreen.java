package com.stal111.forbidden_arcanus.client.gui.screen;

import com.google.common.collect.ImmutableList;
import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.common.block.entity.forge.HephaestusForgeLevel;
import com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssenceType;
import com.stal111.forbidden_arcanus.common.inventory.EnhancerSlot;
import com.stal111.forbidden_arcanus.common.inventory.HephaestusForgeMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.Slot;

import javax.annotation.Nonnull;
import java.util.List;

/**
 * Hephaestus Forge Screen
 * Forbidden Arcanus - com.stal111.forbidden_arcanus.client.gui.screen.HephaestusForgeScreen
 *
 * @author stal111
 * @since 2021-06-28
 */
public class HephaestusForgeScreen extends AbstractContainerScreen<HephaestusForgeMenu> {

    public static final ResourceLocation TEXTURES = ForbiddenArcanus.location("textures/gui/container/hephaestus_forge.png");

    public static final List<EssenceBarDefinition> ESSENCE_BAR_DEFINITIONS = ImmutableList.of(
            new EssenceBarDefinition(EssenceType.AUREAL, 0, 11, ForbiddenArcanus.location("container/hephaestus_forge/aureal_bar")),
            new EssenceBarDefinition(EssenceType.ECTOPLASM, 1, 23, ForbiddenArcanus.location("container/hephaestus_forge/ectoplasm_bar")),
            new EssenceBarDefinition(EssenceType.BLOOD, 2, 147, ForbiddenArcanus.location("container/hephaestus_forge/blood_bar")),
            new EssenceBarDefinition(EssenceType.EXPERIENCE, 3, 159, ForbiddenArcanus.location("container/hephaestus_forge/experience_bar"))
    );

    public HephaestusForgeScreen(HephaestusForgeMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.titleLabelY -= 2;
        this.inventoryLabelY += 2;
    }

    @Override
    public void render(@Nonnull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        super.render(guiGraphics, mouseX, mouseY, partialTicks);

        for (int i = 0; i < this.menu.slots.size(); i++) {
            Slot slot = this.menu.slots.get(i);

            if (slot instanceof EnhancerSlot) {
                int posX = mouseX - this.leftPos;
                int posY = mouseY - this.topPos;

                if (posX >= (slot.x - 1) && posX < (slot.x + 16 + 1) && posY >= (slot.y - 1) && posY < (slot.y + 16 + 1)) {
                    this.hoveredSlot = slot;
                }
            }
        }

        this.renderTooltip(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(@Nonnull GuiGraphics guiGraphics, float partialTicks, int x, int y) {
        guiGraphics.blit(TEXTURES, this.getGuiLeft(), this.getGuiTop(), 0, 0, this.getXSize(), this.getYSize(), 256, 256);

        guiGraphics.blit(TEXTURES, this.getGuiLeft() - 26, this.getGuiTop() + 16, 176, 61, 29, 51, 256, 256);
        guiGraphics.blit(TEXTURES, this.getGuiLeft() + 172, this.getGuiTop() + 16, 206, 61, 29, 51, 256, 256);

        for (Slot slotItemHandler : this.menu.slots) {
            if (slotItemHandler instanceof EnhancerSlot enhancerSlot) {
                this.renderEnhancerSlot(enhancerSlot, guiGraphics, this.getGuiLeft(), this.getGuiTop());
            }
        }

        HephaestusForgeLevel level = this.menu.getLevel();

        for (EssenceBarDefinition definition : ESSENCE_BAR_DEFINITIONS) {
            this.renderBar(guiGraphics, definition, definition.getMaxAmount(level));
        }
    }

    @Override
    protected void renderTooltip(@Nonnull GuiGraphics guiGraphics, int x, int y) {
        super.renderTooltip(guiGraphics, x, y);
        int posX = x - this.getGuiLeft();
        int posY = y - this.getGuiTop();

        this.renderBarsTooltip(guiGraphics, posX, posY, x, y);

        Slot slot = this.getSlotUnderMouse();

        if (slot instanceof EnhancerSlot enhancerSlot && this.menu.isSlotLocked(enhancerSlot.getSlotIndex())) {
            guiGraphics.renderTooltip(this.font, enhancerSlot.getLockedDescription(), x, y);
        }
    }

    private void renderBarsTooltip(GuiGraphics guiGraphics, int x, int y, int screenX, int screenY) {
        if (!(y >= 19 && y <= 68)) {
            return;
        }

        ContainerData data = this.menu.getHephaestusForgeData();
        HephaestusForgeLevel level = this.menu.getLevel();

        for (EssenceBarDefinition definition : ESSENCE_BAR_DEFINITIONS) {
            if (x >= definition.x() - 1 && x <= definition.x() + 6) {
                guiGraphics.renderTooltip(this.font, definition.buildComponent(data, level), screenX, screenY);
                break;
            }
        }
    }

    private void renderBar(GuiGraphics guiGraphics, EssenceBarDefinition definition, int max) {
        int ySize = max <= 0 ? 0 : Math.min(32, Math.round(32.0F * this.menu.getHephaestusForgeData().get(definition.dataKey()) / max));
        if (ySize > 0) {
            guiGraphics.blitSprite(definition.sprite(), 6, 32, 0, 32 - ySize, this.getGuiLeft() + definition.x(), this.getGuiTop() + 22 + 32 - ySize, 6, ySize);
        }
    }

    public void renderEnhancerSlot(EnhancerSlot slot, GuiGraphics guiGraphics, int guiLeft, int guiTop) {
        if (this.menu.isSlotLocked(slot.getSlotIndex())) {
            guiGraphics.blitSprite(ForbiddenArcanus.location("container/locked_slot"), guiLeft + slot.x - 2, guiTop + slot.y - 2, 20, 20);
        }
    }

    private record EssenceBarDefinition(EssenceType type, int dataKey, int x, ResourceLocation sprite) {

        public int getMaxAmount(HephaestusForgeLevel level) {
            return level.getMaxAmount(this.type);
        }

        public MutableComponent buildComponent(ContainerData data, HephaestusForgeLevel level) {
            return this.type.getComponent().copy().append(": " + data.get(this.dataKey) + "/" + this.getMaxAmount(level));
        }
    }
}
