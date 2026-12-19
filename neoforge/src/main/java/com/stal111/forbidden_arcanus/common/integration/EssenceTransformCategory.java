package com.stal111.forbidden_arcanus.common.integration;

import com.stal111.forbidden_arcanus.common.item.crafting.EssenceTransformRecipe;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;

public class EssenceTransformCategory implements IRecipeCategory<EssenceTransformRecipe> {

    private static final int WIDTH = 116;
    private static final int HEIGHT = 40;

    private final IDrawable icon;
    private final IDrawable slot;
    private final IDrawable arrow;
    private final java.util.Map<com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssenceType, mezz.jei.api.gui.drawable.IDrawableStatic> essenceIcons = new java.util.EnumMap<>(com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssenceType.class);

    public EssenceTransformCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(Items.CAULDRON));
        this.slot = guiHelper.getSlotDrawable();
        this.arrow = guiHelper.getRecipeArrow();
        for (com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssenceType type : com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssenceType.values()) {
            this.essenceIcons.put(type, com.stal111.forbidden_arcanus.common.integration.hephaestus_forge.EssenceInfo.icon(guiHelper, type));
        }
    }

    @Override
    public @NotNull RecipeType<EssenceTransformRecipe> getRecipeType() {
        return ForbiddenArcanusJEIPlugin.ESSENCE_TRANSFORM;
    }

    @Override
    public @NotNull Component getTitle() {
        return Component.translatable("jei.forbidden_arcanus.category.essence_transform");
    }

    @Override
    public @NotNull IDrawable getIcon() {
        return this.icon;
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public void setRecipe(@NotNull IRecipeLayoutBuilder builder, @NotNull EssenceTransformRecipe recipe, @NotNull IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 1, 5).addIngredients(recipe.input());
        builder.addSlot(RecipeIngredientRole.CATALYST, 33, 5).addItemStack(new ItemStack(Items.CAULDRON));
        builder.addSlot(RecipeIngredientRole.OUTPUT, 95, 5).addItemStack(recipe.result());
    }

    @Override
    public void draw(@NotNull EssenceTransformRecipe recipe, @NotNull IRecipeSlotsView recipeSlotsView, @NotNull GuiGraphics graphics, double mouseX, double mouseY) {
        this.slot.draw(graphics, 0, 4);
        this.slot.draw(graphics, 32, 4);
        this.slot.draw(graphics, 94, 4);
        this.arrow.draw(graphics, 62, 5);
        com.stal111.forbidden_arcanus.common.integration.hephaestus_forge.EssenceInfo.drawIcon(graphics, this.essenceIcons.get(recipe.essence().type()), 32, 26);
        graphics.drawString(Minecraft.getInstance().font, String.valueOf(recipe.essence().amount()), 47, 28, 0xFF808080, false);
    }
}
