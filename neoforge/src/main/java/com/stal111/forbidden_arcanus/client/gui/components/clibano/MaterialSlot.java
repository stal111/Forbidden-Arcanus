package com.stal111.forbidden_arcanus.client.gui.components.clibano;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MoltenMaterial;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.SelectedOutput;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.SelectedSlotState;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public class MaterialSlot extends AbstractClibanoSlot {

    private static final Identifier MATERIAL_SLOT_SPRITE = ForbiddenArcanus.identifier("container/clibano/material_slot");
    private static final Identifier MATERIAL_SLOT_SELECTED_SPRITE = ForbiddenArcanus.identifier("container/clibano/material_slot_selected");
    private static final Identifier MATERIAL_SLOT_HIGHLIGHTED_SPRITE = ForbiddenArcanus.identifier("container/clibano/material_slot_highlighted");
    private static final Identifier MATERIAL_FULLNESS_SPRITE = ForbiddenArcanus.identifier("container/clibano/material_fullness");

    private static final Function<Integer, MutableComponent> MATERIAL_CAPACITY_TEXT = amount -> Component.translatable("container.forbidden_arcanus.clibano.material_capacity", amount);
    private static final Function<Integer, MutableComponent> MATERIAL_RESIDUE_TEXT = amount -> Component.translatable("container.forbidden_arcanus.clibano.material_residue", amount);

    private final MoltenMaterial material;
    private final ItemStack result;

    public MaterialSlot(MoltenMaterial moltenMaterial, int x, int y, Component message, SelectedSlotState selectedSlotState) {
        super(x, y, message, selectedSlotState, new WidgetSprites(MATERIAL_SLOT_SELECTED_SPRITE, MATERIAL_SLOT_SPRITE, MATERIAL_SLOT_SELECTED_SPRITE, MATERIAL_SLOT_HIGHLIGHTED_SPRITE));
        this.material = moltenMaterial;
        this.result = moltenMaterial.type().value().result().create();
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor guiGraphics) {
        guiGraphics.blitSprite(GuiPipeline.TEXTURED, this.getSprite(), this.getX(), this.getY(), this.width, this.height);
        guiGraphics.fakeItem(this.result, this.getX() + 4, this.getY() + 4);

        int width = Mth.ceil(this.material.getFullnessPercentage() * 20.0F);
        guiGraphics.blitSprite(GuiPipeline.TEXTURED, MATERIAL_FULLNESS_SPRITE, 20, 5, 0, 0, this.getX() + 2, this.getY() + 27, width, 5);

        if (this.isHovered()) {
            Component amount = getAmountComponent(this.material);
            MutableComponent capacity = MATERIAL_CAPACITY_TEXT.apply(this.material.type().value().maxAmount() / MoltenMaterial.INGOT_AMOUNT).withStyle(ChatFormatting.GRAY);

            guiGraphics.setTooltipForNextFrame(Minecraft.getInstance().font, List.of(amount, capacity), Optional.empty(), guiGraphics.mouseX(), guiGraphics.mouseY());
        }
    }

    public static Component getAmountComponent(MoltenMaterial material) {
        int amount = material.amount();
        int ingots = amount / MoltenMaterial.INGOT_AMOUNT;
        int residue = amount % MoltenMaterial.INGOT_AMOUNT;

        MutableComponent component = Component.literal(ingots + " ").append(material.type().value().result().create().getItemName());

        if (residue > 0) {
            component.append(MATERIAL_RESIDUE_TEXT.apply(residue));
        }

        return component;
    }

    @Override
    protected SelectedOutput getSlotContent() {
        return new SelectedOutput.Material(this.material.type());
    }
}
