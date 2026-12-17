package com.stal111.forbidden_arcanus.client.gui.components.clibano;

import com.mojang.datafixers.util.Either;
import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MoltenMaterial;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MoltenMaterialType;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.SelectedSlotState;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class MaterialSlot extends AbstractClibanoSlot {

    private static final ResourceLocation SLOT = ForbiddenArcanus.location("container/clibano/material_slot");
    private static final ResourceLocation SLOT_SELECTED = ForbiddenArcanus.location("container/clibano/material_slot_selected");
    private static final ResourceLocation SLOT_HIGHLIGHTED = ForbiddenArcanus.location("container/clibano/material_slot_highlighted");
    private static final ResourceLocation FULLNESS = ForbiddenArcanus.location("container/clibano/material_fullness");

    private final MoltenMaterial material;
    private final ItemStack result;

    public MaterialSlot(MoltenMaterial material, int x, int y, SelectedSlotState selectedSlotState) {
        super(x, y, Component.empty(), selectedSlotState, new WidgetSprites(SLOT_SELECTED, SLOT, SLOT_HIGHLIGHTED, SLOT_HIGHLIGHTED));
        this.material = material;
        this.result = material.type().value().createResult();
    }

    public static Component getAmountComponent(MoltenMaterial material) {
        int ingots = material.amount() / 9;
        int residue = material.amount() % 9;
        MutableComponent component = Component.literal(ingots + " ").append(material.type().value().createResult().getHoverName());
        if (residue > 0) {
            component.append(", ").append(Component.translatable("container.forbidden_arcanus.clibano.residue", residue));
        }
        return component;
    }

    @Override
    protected void renderWidget(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.blitSprite(this.getSprite(), this.getX(), this.getY(), this.width, this.height);
        graphics.renderFakeItem(this.result, this.getX() + 4, this.getY() + 4);
        int width = Mth.ceil(this.material.getFullnessPercentage() * 20.0F);
        if (width > 0) {
            graphics.blitSprite(FULLNESS, 20, 5, 0, 0, this.getX() + 2, this.getY() + 27, width, 5);
        }
        if (this.isHovered()) {
            Component capacity = Component.translatable("container.forbidden_arcanus.clibano.capacity", this.material.type().value().maxAmount() / 9).withStyle(ChatFormatting.GRAY);
            graphics.renderComponentTooltip(Minecraft.getInstance().font, List.of(getAmountComponent(this.material), capacity), mouseX, mouseY);
        }
    }

    @Override
    protected Either<Holder<MoltenMaterialType>, ResourceLocation> getSlotContent() {
        return Either.left(this.material.type());
    }

    @Override
    protected boolean isSelected(Either<Holder<MoltenMaterialType>, ResourceLocation> either) {
        return either.left().map(type -> type.equals(this.material.type())).orElse(false);
    }
}
