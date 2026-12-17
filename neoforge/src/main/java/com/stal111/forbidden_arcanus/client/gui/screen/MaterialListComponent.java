package com.stal111.forbidden_arcanus.client.gui.screen;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.client.gui.components.clibano.AbstractClibanoSlot;
import com.stal111.forbidden_arcanus.client.gui.components.clibano.AlloySlot;
import com.stal111.forbidden_arcanus.client.gui.components.clibano.MaterialSlot;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MaterialStorage;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MoltenMaterial;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.SelectedSlotState;
import com.stal111.forbidden_arcanus.common.item.crafting.ClibanoAlloyingRecipe;
import com.stal111.forbidden_arcanus.core.init.ModRecipeTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class MaterialListComponent implements Renderable, GuiEventListener, NarratableEntry {

    private static final ResourceLocation TEXTURE = ForbiddenArcanus.location("textures/gui/container/material_list.png");
    private static final ResourceLocation OVERLAY_TEXTURE = ForbiddenArcanus.location("textures/gui/container/material_list_overlay.png");
    private static final ResourceLocation SCROLLER = ForbiddenArcanus.location("container/clibano/scroller");
    private static final ResourceLocation SCROLLER_DISABLED = ForbiddenArcanus.location("container/clibano/scroller_disabled");
    private static final int SCROLLER_WIDTH = 11;
    private static final int SCROLLER_HEIGHT = 37;

    private final List<AbstractClibanoSlot> slots = new ArrayList<>();
    private final MaterialStorage materialStorage;
    private final SelectedSlotState selectedSlotState;
    private Minecraft minecraft;
    private int xOrigin;
    private int yOrigin;
    private ScreenRectangle scrollArea = ScreenRectangle.empty();
    private int scrollbarX;
    private int scrollbarY;
    private int maxScroll;
    private int scrollAmount;
    private boolean scrolling;

    public MaterialListComponent(MaterialStorage materialStorage, SelectedSlotState selectedSlotState) {
        this.materialStorage = materialStorage;
        this.selectedSlotState = selectedSlotState;
    }

    public void init(Minecraft minecraft, int xOrigin, int yOrigin) {
        this.minecraft = minecraft;
        this.xOrigin = xOrigin;
        this.yOrigin = yOrigin;
        this.scrollArea = new ScreenRectangle(xOrigin + 12, yOrigin + 34, 104, 118);
        this.scrollbarX = xOrigin + 119;
        this.scrollbarY = yOrigin + 34;
        this.scrollAmount = 0;
        this.scrolling = false;
        this.updateSlots();
    }

    public void updateSlots() {
        this.slots.clear();
        List<MoltenMaterial> materials = this.materialStorage.getAll();
        for (MoltenMaterial material : materials) {
            int index = this.slots.size();
            this.slots.add(new MaterialSlot(material, this.slotX(index), this.slotY(index), this.selectedSlotState));
        }
        if (this.minecraft != null && this.minecraft.level != null) {
            List<RecipeHolder<ClibanoAlloyingRecipe>> recipes = new ArrayList<>(this.minecraft.level.getRecipeManager().getAllRecipesFor(ModRecipeTypes.CLIBANO_ALLOYING.get()));
            recipes.sort(Comparator.comparing(holder -> holder.id().toString()));
            for (RecipeHolder<ClibanoAlloyingRecipe> recipe : recipes) {
                int index = this.slots.size();
                this.slots.add(new AlloySlot(recipe, this.slotX(index), this.slotY(index), this.selectedSlotState));
            }
        }
        int rows = (this.slots.size() + 3) / 4;
        this.maxScroll = Math.max(0, rows * 36 + 3 - this.scrollArea.height());
        this.scrollAmount = Mth.clamp(this.scrollAmount, 0, this.maxScroll);
    }

    private int slotX(int index) {
        return this.xOrigin + 12 + (index % 4) * 26;
    }

    private int slotY(int index) {
        return this.yOrigin + 35 + (index / 4) * 36 - this.scrollAmount;
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.blit(TEXTURE, this.xOrigin, this.yOrigin, 0, 0, 133, 186, 256, 256);
        boolean inArea = this.isMouseOverScrollArea(mouseX, mouseY);
        graphics.enableScissor(this.scrollArea.left(), this.scrollArea.top(), this.scrollArea.right(), this.scrollArea.bottom());
        for (AbstractClibanoSlot slot : this.slots) {
            slot.render(graphics, inArea ? mouseX : -1, inArea ? mouseY : -1, partialTick);
        }
        graphics.disableScissor();
        graphics.blit(OVERLAY_TEXTURE, this.xOrigin, this.yOrigin, 0, 0, 133, 186, 256, 256);
        int y = this.scrollbarY;
        if (this.maxScroll != 0) {
            y = this.scrollAmount * (this.scrollArea.height() - SCROLLER_HEIGHT) / this.maxScroll + this.scrollbarY;
        }
        graphics.blitSprite(this.maxScroll == 0 ? SCROLLER_DISABLED : SCROLLER, this.scrollbarX, y, SCROLLER_WIDTH, SCROLLER_HEIGHT);
    }

    public int getWidth() {
        return 133;
    }

    @Override
    public void setFocused(boolean focused) {
    }

    @Override
    public boolean isFocused() {
        return false;
    }

    @Override
    public @NotNull NarrationPriority narrationPriority() {
        return NarrationPriority.HOVERED;
    }

    @Override
    public void updateNarration(@NotNull NarrationElementOutput output) {
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        this.scrolling = false;
        if (this.maxScroll != 0 && this.isMouseOverScrollbar(mouseX, mouseY)) {
            this.scrolling = true;
            this.scrollTo(mouseY);
            return true;
        }
        if (!this.isMouseOverScrollArea(mouseX, mouseY)) {
            return false;
        }
        for (AbstractClibanoSlot slot : this.slots) {
            if (slot.mouseClicked(mouseX, mouseY, button)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.scrolling && this.maxScroll != 0) {
            this.scrollTo(mouseY);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (!this.isMouseOverScrollArea(mouseX, mouseY) && !this.isMouseOverScrollbar(mouseX, mouseY)) {
            return false;
        }
        this.setScrollAmount(this.scrollAmount - (int) scrollY * 10);
        return true;
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return this.isMouseOverScrollArea(mouseX, mouseY) || this.isMouseOverScrollbar(mouseX, mouseY);
    }

    private void scrollTo(double mouseY) {
        int trackHeight = this.scrollArea.height() - SCROLLER_HEIGHT;
        float progress = ((float) mouseY - this.scrollbarY - SCROLLER_HEIGHT / 2.0F) / (float) trackHeight;
        this.setScrollAmount(Math.round(progress * this.maxScroll));
    }

    private void setScrollAmount(int scroll) {
        int old = this.scrollAmount;
        this.scrollAmount = Mth.clamp(scroll, 0, this.maxScroll);
        for (AbstractClibanoSlot slot : this.slots) {
            slot.setY(slot.getY() + (old - this.scrollAmount));
        }
    }

    private boolean isMouseOverScrollbar(double mouseX, double mouseY) {
        return mouseX >= this.scrollbarX && mouseX < this.scrollbarX + SCROLLER_WIDTH && mouseY >= this.scrollbarY && mouseY < this.scrollbarY + this.scrollArea.height();
    }

    private boolean isMouseOverScrollArea(double mouseX, double mouseY) {
        return mouseX >= this.scrollArea.left() && mouseX <= this.scrollArea.right() && mouseY >= this.scrollArea.top() && mouseY <= this.scrollArea.bottom();
    }
}
