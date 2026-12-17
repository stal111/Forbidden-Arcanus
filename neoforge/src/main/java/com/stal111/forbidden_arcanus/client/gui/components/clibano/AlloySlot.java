package com.stal111.forbidden_arcanus.client.gui.components.clibano;

import com.mojang.datafixers.util.Either;
import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MoltenMaterialType;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.SelectedSlotState;
import com.stal111.forbidden_arcanus.common.item.crafting.ClibanoAlloyingRecipe;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class AlloySlot extends AbstractClibanoSlot {

    private static final ResourceLocation SLOT = ForbiddenArcanus.location("container/clibano/alloy_slot");
    private static final ResourceLocation SLOT_SELECTED = ForbiddenArcanus.location("container/clibano/alloy_slot_selected");
    private static final ResourceLocation SLOT_HIGHLIGHTED = ForbiddenArcanus.location("container/clibano/alloy_slot_highlighted");

    private final RecipeHolder<ClibanoAlloyingRecipe> recipe;
    private final ItemStack result;

    public AlloySlot(RecipeHolder<ClibanoAlloyingRecipe> recipe, int x, int y, SelectedSlotState selectedSlotState) {
        super(x, y, Component.empty(), selectedSlotState, new WidgetSprites(SLOT_SELECTED, SLOT, SLOT_HIGHLIGHTED, SLOT_HIGHLIGHTED));
        this.recipe = recipe;
        this.result = recipe.value().result().copy();
    }

    @Override
    protected Either<Holder<MoltenMaterialType>, ResourceLocation> getSlotContent() {
        return Either.right(this.recipe.id());
    }

    @Override
    protected boolean isSelected(Either<Holder<MoltenMaterialType>, ResourceLocation> either) {
        return either.right().map(id -> id.equals(this.recipe.id())).orElse(false);
    }

    @Override
    protected void renderWidget(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.blitSprite(this.getSprite(), this.getX(), this.getY(), this.width, this.height);
        graphics.renderFakeItem(this.result, this.getX() + 4, this.getY() + 4);
        if (this.isHovered()) {
            List<Component> lines = new ArrayList<>();
            lines.add(this.result.getHoverName());
            lines.add(Component.translatable("container.forbidden_arcanus.clibano.requires").withStyle(ChatFormatting.GRAY));
            this.recipe.value().requiredMaterials().forEach(material -> lines.add(CommonComponents.space().append(MaterialSlot.getAmountComponent(material).copy().withStyle(ChatFormatting.GRAY))));
            graphics.renderComponentTooltip(Minecraft.getInstance().font, lines, mouseX, mouseY);
        }
    }
}
