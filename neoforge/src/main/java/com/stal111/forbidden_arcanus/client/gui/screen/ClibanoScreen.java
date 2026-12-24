package com.stal111.forbidden_arcanus.client.gui.screen;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.client.gui.components.EssenceBar;
import com.stal111.forbidden_arcanus.client.gui.components.EssenceBarType;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.ClibanoFireType;
import com.stal111.forbidden_arcanus.common.inventory.ClibanoMenu;
import com.stal111.forbidden_arcanus.common.item.enhancer.EnhancerHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.*;

public class ClibanoScreen extends AbstractContainerScreen<ClibanoMenu> {

    private static final Identifier CONTAINER_TEXTURE = ForbiddenArcanus.identifier("textures/gui/container/clibano.png");
    private static final Map<ClibanoFireType, Identifier> LIT_PROGRESS_SPRITES = Util.make(new EnumMap<>(ClibanoFireType.class), map -> {
        map.put(ClibanoFireType.FIRE, ForbiddenArcanus.identifier("container/clibano/lit_progress"));
        map.put(ClibanoFireType.SOUL_FIRE, ForbiddenArcanus.identifier("container/clibano/soul_lit_progress"));
        map.put(ClibanoFireType.ENCHANTED_FIRE, ForbiddenArcanus.identifier("container/clibano/enchanted_lit_progress"));
    });
    private static final Identifier ECTOPLASM_PROGRESS_SPRITE = ForbiddenArcanus.identifier("container/clibano/ectoplasm_progress");
    private static final Identifier SMELT_PROGRESS_SPRITE = ForbiddenArcanus.identifier("container/clibano/smelt_progress");
    private static final Identifier SMELT_PROGRESS_OVERLAY_SPRITE = ForbiddenArcanus.identifier("container/clibano/smelt_progress_overlay");
    private static final Identifier RESULT_PROGRESS_SPRITE = ForbiddenArcanus.identifier("container/clibano/result_progress");

    private static final Tooltip DUPLICATE_ENHANCER_TOOLTIP = Tooltip.create(Component.translatable("container.forbidden_arcanus.slot.duplicate_enhancer").withStyle(ChatFormatting.RED));

    private static final Map<Identifier, Tooltip> TOOLTIP_FOR_SLOT = Util.make(new HashMap<>(), map -> {
        map.put(ClibanoMenu.FUEL_SLOT_BACKGROUND, Tooltip.create(Component.translatable("container.forbidden_arcanus.clibano.slot.fuel")));
        map.put(ClibanoMenu.ECTOPLASM_SLOT_BACKGROUND, Tooltip.create(Component.translatable("container.forbidden_arcanus.clibano.slot.ectoplasm")));
    });

    private final MaterialListComponent materialList;

    public ClibanoScreen(ClibanoMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 176, 221);
        this.titleLabelY -= 2;
        this.inventoryLabelY += 2;

        this.materialList = new MaterialListComponent(menu.getStoredMaterials(), menu.getSelectedMaterialState(), menu::getEnhancers);
    }

    @Override
    protected void init() {
        super.init();

        int totalWidth = this.imageWidth + 2 + this.materialList.getWidth();
        int totalLeft = (this.width - totalWidth) / 2;

        this.leftPos = totalLeft + 2 + this.materialList.getWidth();
        this.updateScreenPositions();

        this.materialList.init(this.minecraft, totalLeft, this.getTopPos());

        this.addRenderableWidget(this.materialList);
        this.addRenderableWidget(new EssenceBar(this.getLeftPos() + 74, this.getTopPos() + 83, EssenceBarType.CLIBANO_ECTOPLASM, this.menu::getEssenceStorage));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics) {
        super.extractBackground(guiGraphics);

        guiGraphics.blit(GuiPipeline.TEXTURED, CONTAINER_TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);

        // Lit Progress
        float litProgress = this.menu.getLitProgress();
        if (litProgress > 0.0F) {
            int height = Mth.ceil(litProgress * 17.0F);
            guiGraphics.blitSprite(GuiPipeline.TEXTURED, LIT_PROGRESS_SPRITES.get(this.menu.getFireType()), 18, 18, 0, 17 - height, this.leftPos + 79, this.topPos + 58 + 17 - height, 18, height);
        }

        float ectoplasmProgress = this.menu.getEctoplasmProgress();
        if (ectoplasmProgress > 0.0F) {
            int height = Mth.ceil(ectoplasmProgress * 15.0F);
            guiGraphics.blitSprite(GuiPipeline.TEXTURED, ECTOPLASM_PROGRESS_SPRITE, 18, 18, 0, 16 - height, this.leftPos + 79, this.topPos + 58 + 16 - height, 18, height);
        }

        this.extractSmeltProgress(guiGraphics, this.menu.getCookingProgress(0), 49);
        this.extractSmeltProgress(guiGraphics, this.menu.getCookingProgress(1), 119);

        // Result Progress
        float resultProgress = this.menu.getResultProgress();

        int height = Math.round(resultProgress * 13.0F);
        guiGraphics.blitSprite(GuiPipeline.TEXTURED, RESULT_PROGRESS_SPRITE, 10, 13, 0, 0, this.leftPos + 121, this.topPos + 63, 10, height);
    }

    private void extractSmeltProgress(GuiGraphicsExtractor guiGraphics, float progress, int xOffset) {
        int progressPixels = Math.round(progress * 34.0F);

        if (progressPixels > 0) {
            int height = Math.min(progressPixels + 1, 34);
            guiGraphics.blitSprite(GuiPipeline.TEXTURED, SMELT_PROGRESS_SPRITE, 8, 34, 0, 34 - height, this.leftPos + xOffset, this.topPos + 19, 8, height);
        }

        guiGraphics.blitSprite(GuiPipeline.TEXTURED, SMELT_PROGRESS_OVERLAY_SPRITE, 8, 3, 0, 0, this.leftPos + xOffset, this.topPos + 18, 8, 3);
    }

    @Override
    protected void updateSlotWidgets() {
        List<SlotWidget> widgets = new ArrayList<>();

        for (Slot slot : this.menu.slots) {
            widgets.add(
                    new SlotWidget(
                            slot,
                            this.minecraft,
                            this.imageWidth,
                            this.leftPos,
                            this.topPos,
                            SlotWidget.defaultTooltipWithCustomEmpty(this.minecraft, this::createEmptySlotTooltip)
                    )
            );
        }

        this.setSlotWidgets(widgets);
    }

    private @Nullable Tooltip createEmptySlotTooltip(Slot slot) {
        if (this.menu.isEnhancerSlot(slot)) {
            ItemStack carried = this.menu.getCarried();

            if (EnhancerHelper.isEnhancer(carried) && !slot.mayPlace(carried)) {
                return DUPLICATE_ENHANCER_TOOLTIP;
            }
        }

        return TOOLTIP_FOR_SLOT.getOrDefault(slot.getNoItemIcon(), null);
    }

    @Override
    protected boolean hasClickedOutside(double mx, double my) {
        return super.hasClickedOutside(mx, my) && !this.materialList.isMouseOver(mx, my);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent mouseButtonEvent, boolean isDoubleClick) {
        if (this.materialList.mouseClicked(mouseButtonEvent, isDoubleClick)) {
            this.setFocused(this.materialList);
            return true;
        }

        return super.mouseClicked(mouseButtonEvent, isDoubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent mouseButtonEvent, double dragX, double dragY) {
        if (this.materialList.mouseDragged(mouseButtonEvent, dragX, dragY)) {
            return true;
        }

        return super.mouseDragged(mouseButtonEvent, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent mouseButtonEvent) {
        this.materialList.mouseReleased(mouseButtonEvent);

        return super.mouseReleased(mouseButtonEvent);
    }

    public MaterialListComponent getMaterialList() {
        return this.materialList;
    }
}
