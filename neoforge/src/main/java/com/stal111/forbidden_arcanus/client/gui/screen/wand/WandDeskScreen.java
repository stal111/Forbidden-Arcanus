package com.stal111.forbidden_arcanus.client.gui.screen.wand;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.common.inventory.wand.WandDeskMenu;
import com.stal111.forbidden_arcanus.common.network.serverbound.CraftWandPayload;
import com.stal111.forbidden_arcanus.core.init.ModDataComponents;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

public class WandDeskScreen extends AbstractContainerScreen<WandDeskMenu> {

    private static final ResourceLocation BACKGROUND = ForbiddenArcanus.location("textures/gui/container/wand_desk_edit.png");
    private static final ResourceLocation SLOT_HIGHLIGHT = ForbiddenArcanus.location("container/slot/slot_highlight");
    private static final ResourceLocation ANIMATION = ForbiddenArcanus.location("container/wand_desk/animation/wand_creation");
    private static final WidgetSprites CREATE_SPRITES = new WidgetSprites(ForbiddenArcanus.location("container/wand_desk/create_button"), ForbiddenArcanus.location("container/wand_desk/create_button_disabled"), ForbiddenArcanus.location("container/wand_desk/create_button_highlighted"));
    private static final Component CREATE = Component.translatable("container.forbidden_arcanus.wand_desk.create");
    private static final int FRAMES = 11;
    private static final float FRAME_DURATION = 1.7F;

    private ImageButton createButton;
    private int animationTick = -1;

    public WandDeskScreen(WandDeskMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 231;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void init() {
        super.init();
        this.createButton = this.addRenderableWidget(new ImageButton(this.leftPos + 146, this.topPos + 106, 20, 20, CREATE_SPRITES, button -> {
            PacketDistributor.sendToServer(CraftWandPayload.INSTANCE);
            this.animationTick = 0;
        }, CREATE));
        this.createButton.setTooltip(Tooltip.create(CREATE));
        this.createButton.active = this.menu.canCraftWand();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        this.createButton.active = this.menu.canCraftWand();
        if (this.animationTick >= 0 && ++this.animationTick >= FRAME_DURATION * FRAMES) {
            this.animationTick = -1;
        }
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        if (this.animationTick >= 0) {
            int frame = Math.min(FRAMES - 1, (int) (this.animationTick / FRAME_DURATION));
            graphics.blitSprite(ANIMATION.withSuffix("_" + frame), this.leftPos + 24, this.topPos + 12, 128, 128);
        }
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(BACKGROUND, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
    }

    @Override
    protected void renderTooltip(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderTooltip(graphics, mouseX, mouseY);
        if (this.menu.getCarried().isEmpty() && this.hoveredSlot instanceof WandDeskMenu.InputSlot slot && !slot.hasItem()) {
            graphics.renderTooltip(this.font, this.font.split(slot.getOnboardingTooltip(), 115), mouseX, mouseY);
        }
    }

    @Override
    protected void renderSlot(@NotNull GuiGraphics graphics, @NotNull Slot slot) {
        if (slot.getItem().has(ModDataComponents.PROVIDES_WAND_MATERIAL)) {
            graphics.blitSprite(SLOT_HIGHLIGHT, slot.x, slot.y, 16, 16);
        }
        super.renderSlot(graphics, slot);
    }
}
