package com.stal111.forbidden_arcanus.common.integration.hephaestus_forge;

import mezz.jei.api.gui.drawable.IDrawableStatic;
import net.minecraft.client.gui.GuiGraphics;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssenceType;
import com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssencesDefinition;
import mezz.jei.api.helpers.IGuiHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.Arrays;
import java.util.List;

/**
 * @author stal111
 * @since 2023-06-05
 */
public record EssenceInfo(IDrawableStatic drawable, EssenceType type, int posX, int posY) {

    private static final int SIZE = 12;

    public static List<EssenceInfo> create(IGuiHelper helper, int startX, int startY) {
        return Arrays.stream(EssenceType.values())
                .map(type -> new EssenceInfo(icon(helper, type), type, startX + (16 * type.ordinal()), startY))
                .toList();
    }

    public static IDrawableStatic icon(IGuiHelper helper, EssenceType type) {
        int size = type.getIconSize();
        return helper.drawableBuilder(type.getIconTexture(), 0, 0, size, size).setTextureSize(size, size).build();
    }

    public static void drawIcon(GuiGraphics graphics, IDrawableStatic icon, int x, int y) {
        icon.draw(graphics, x + (SIZE - icon.getWidth()) / 2, y + (SIZE - icon.getHeight()) / 2);
    }

    public void draw(GuiGraphics graphics) {
        drawIcon(graphics, this.drawable, this.posX, this.posY);
    }

    public boolean shouldDisplayTooltip(double mouseX, double mouseY) {
        return mouseX >= this.posX && mouseY >= this.posY && mouseX <= this.posX + SIZE && mouseY <= this.posY + SIZE;
    }

    public Component getTooltip(EssencesDefinition definition) {
        return Component.translatable("jei.forbidden_arcanus.hephaestus_smithing.required_essence", type.getComponent(), definition.get(this.type));
    }
}
