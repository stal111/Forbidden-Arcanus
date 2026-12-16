package com.stal111.forbidden_arcanus.client.gui.screen;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.ClibanoFireType;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.ClibanoMainBlockEntity;
import com.stal111.forbidden_arcanus.common.inventory.clibano.ClibanoMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

import java.util.EnumMap;
import java.util.Map;

public class ClibanoScreen extends AbstractContainerScreen<ClibanoMenu> {

    private static final ResourceLocation TEXTURE = ForbiddenArcanus.location("textures/gui/container/clibano.png");
    private static final Map<ClibanoFireType, ResourceLocation> LIT_PROGRESS = Util.make(new EnumMap<>(ClibanoFireType.class), map -> {
        map.put(ClibanoFireType.FIRE, ForbiddenArcanus.location("container/clibano/lit_progress"));
        map.put(ClibanoFireType.SOUL_FIRE, ForbiddenArcanus.location("container/clibano/soul_lit_progress"));
        map.put(ClibanoFireType.ENCHANTED_FIRE, ForbiddenArcanus.location("container/clibano/enchanted_lit_progress"));
    });
    private static final ResourceLocation ECTOPLASM_PROGRESS = ForbiddenArcanus.location("container/clibano/ectoplasm_progress");
    private static final ResourceLocation ECTOPLASM_BAR = ForbiddenArcanus.location("container/clibano/ectoplasm_bar");
    private static final ResourceLocation SMELT_PROGRESS = ForbiddenArcanus.location("container/clibano/smelt_progress");
    private static final ResourceLocation SMELT_PROGRESS_OVERLAY = ForbiddenArcanus.location("container/clibano/smelt_progress_overlay");
    private static final ResourceLocation RESULT_PROGRESS = ForbiddenArcanus.location("container/clibano/result_progress");

    private final MaterialListComponent materialList;

    public ClibanoScreen(ClibanoMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 221;
        this.titleLabelY -= 2;
        this.inventoryLabelY = this.imageHeight - 94 + 2;
        this.materialList = new MaterialListComponent(menu.getStoredMaterials(), menu.getSelectedMaterialState());
    }

    @Override
    protected void init() {
        super.init();
        int totalWidth = this.imageWidth + 2 + this.materialList.getWidth();
        int totalLeft = (this.width - totalWidth) / 2;
        this.leftPos = totalLeft + 2 + this.materialList.getWidth();
        this.materialList.init(this.minecraft, totalLeft, this.topPos);
        this.addRenderableWidget(this.materialList);
    }

    public MaterialListComponent getMaterialList() {
        return this.materialList;
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
        int barX = this.leftPos + 74;
        int barY = this.topPos + 83;
        if (mouseX >= barX && mouseX < barX + 28 && mouseY >= barY && mouseY < barY + 5) {
            graphics.renderTooltip(this.font, Component.translatable("tooltip.forbidden_arcanus.essence.storage_format", this.menu.getEctoplasm(), ClibanoMainBlockEntity.ECTOPLASM_LIMIT).withStyle(ChatFormatting.WHITE), mouseX, mouseY);
        }
        if (this.hoveredSlot != null && !this.hoveredSlot.hasItem()) {
            int index = this.menu.slots.indexOf(this.hoveredSlot);
            if (index == 0) {
                graphics.renderTooltip(this.font, this.font.split(Component.translatable("container.forbidden_arcanus.clibano.slot.fuel"), 115), mouseX, mouseY);
            } else if (index == 3) {
                graphics.renderTooltip(this.font, this.font.split(Component.translatable("container.forbidden_arcanus.clibano.slot.ectoplasm"), 115), mouseX, mouseY);
            }
        }
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, 256, 256);

        float litProgress = this.menu.getLitProgress();
        if (litProgress > 0.0F) {
            int height = Mth.ceil(litProgress * 17.0F);
            graphics.blitSprite(LIT_PROGRESS.get(this.menu.getFireType()), 18, 18, 0, 17 - height, this.leftPos + 79, this.topPos + 58 + 17 - height, 18, height);
        }
        float ectoplasmProgress = this.menu.getEctoplasmProgress();
        if (ectoplasmProgress > 0.0F) {
            int height = Mth.ceil(ectoplasmProgress * 15.0F);
            graphics.blitSprite(ECTOPLASM_PROGRESS, 18, 18, 0, 16 - height, this.leftPos + 79, this.topPos + 58 + 16 - height, 18, height);
        }

        int[] totals = this.menu.getCookingTotalTimes();
        int[] times = this.menu.getCookingTimes();
        int[] xs = {this.leftPos + 49, this.leftPos + 119};
        for (int i = 0; i < 2; i++) {
            int progress = totals[i] <= 0 ? 0 : Math.round((float) times[i] / (float) totals[i] * 34.0F);
            if (progress > 0) {
                graphics.blitSprite(SMELT_PROGRESS, 8, 34, 0, 34 - (progress + 1), xs[i], this.topPos + 19, 8, progress + 1);
            }
            graphics.blitSprite(SMELT_PROGRESS_OVERLAY, 8, 3, 0, 0, xs[i], this.topPos + 18, 8, 3);
        }

        int resultHeight = Math.round(this.menu.getResultProgress() * 13.0F);
        if (resultHeight > 0) {
            graphics.blitSprite(RESULT_PROGRESS, 10, 13, 0, 0, this.leftPos + 121, this.topPos + 63, 10, resultHeight);
        }

        int barWidth = Mth.floor(28 * Math.min(1.0F, (float) this.menu.getEctoplasm() / ClibanoMainBlockEntity.ECTOPLASM_LIMIT));
        if (barWidth > 0) {
            graphics.blitSprite(ECTOPLASM_BAR, 28, 5, 0, 0, this.leftPos + 74, this.topPos + 83, barWidth, 5);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.materialList.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (this.materialList.mouseScrolled(mouseX, mouseY, scrollX, scrollY)) {
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.materialList.mouseDragged(mouseX, mouseY, button, dragX, dragY)) {
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int button) {
        return super.hasClickedOutside(mouseX, mouseY, guiLeft, guiTop, button) && !this.materialList.isMouseOver(mouseX, mouseY);
    }
}
