package com.stal111.forbidden_arcanus.common.integration;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.client.gui.components.clibano.MaterialSlot;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.ClibanoFireType;
import com.stal111.forbidden_arcanus.common.item.crafting.ClibanoMeltingRecipe;
import com.stal111.forbidden_arcanus.core.init.ModBlocks;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.NotNull;

public class ClibanoMeltingCategory implements IRecipeCategory<ClibanoMeltingRecipe> {

    private static final ResourceLocation TEXTURE = ForbiddenArcanus.location("textures/gui/jei/clibano_melting.png");
    private static final ResourceLocation FULLNESS = ForbiddenArcanus.location("container/clibano/material_fullness");
    private static final int WIDTH = 128;
    private static final int HEIGHT = 92;

    private final IDrawable background;
    private final IDrawable icon;
    private final IDrawableAnimated flame;
    private final IDrawableStatic arrow;
    private final IGuiHelper guiHelper;

    public ClibanoMeltingCategory(IGuiHelper guiHelper) {
        this.guiHelper = guiHelper;
        this.background = guiHelper.createDrawable(TEXTURE, 0, 0, WIDTH, HEIGHT);
        this.icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(ModBlocks.CLIBANO_CORE.get()));
        this.flame = guiHelper.createAnimatedDrawable(guiHelper.createDrawable(TEXTURE, 128, 5, 20, 19), 300, IDrawableAnimated.StartDirection.TOP, true);
        this.arrow = guiHelper.createDrawable(TEXTURE, 128, 24, 10, 13);
    }

    @Override
    public @NotNull RecipeType<ClibanoMeltingRecipe> getRecipeType() {
        return ForbiddenArcanusJEIPlugin.CLIBANO_MELTING;
    }

    @Override
    public @org.jetbrains.annotations.Nullable ResourceLocation getRegistryName(@NotNull ClibanoMeltingRecipe recipe) {
        var level = net.minecraft.client.Minecraft.getInstance().level;
        if (level == null) {
            return null;
        }
        return level.getRecipeManager().getAllRecipesFor(com.stal111.forbidden_arcanus.core.init.ModRecipeTypes.CLIBANO_MELTING.get()).stream()
                .filter(holder -> holder.value() == recipe).map(net.minecraft.world.item.crafting.RecipeHolder::id).findFirst().orElse(null);
    }

    @Override
    public @NotNull Component getTitle() {
        return Component.translatable("jei.forbidden_arcanus.category.clibano_melting");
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
    public void setRecipe(@NotNull IRecipeLayoutBuilder builder, @NotNull ClibanoMeltingRecipe recipe, @NotNull IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 56, 14).addIngredients(recipe.ingredient());
        builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 56, 63).addIngredients(Ingredient.of(ItemTags.COALS));
        builder.addSlot(RecipeIngredientRole.OUTPUT, 96, 38).addItemStack(recipe.result().type().value().createResult())
                .addRichTooltipCallback((view, tooltip) -> {
                    tooltip.clear();
                    tooltip.add(MaterialSlot.getAmountComponent(recipe.result()));
                });
    }

    @Override
    public void draw(@NotNull ClibanoMeltingRecipe recipe, @NotNull IRecipeSlotsView recipeSlotsView, @NotNull GuiGraphics graphics, double mouseX, double mouseY) {
        this.background.draw(graphics);
        this.flame.draw(graphics, 54, 37);
        this.guiHelper.createAnimatedDrawable(this.arrow, recipe.getCookingTime(ClibanoFireType.FIRE), IDrawableAnimated.StartDirection.TOP, false).draw(graphics, 99, 20);
        int width = Mth.ceil(recipe.result().getFullnessPercentage() * 20.0F);
        if (width > 0) {
            graphics.blitSprite(FULLNESS, 20, 5, 0, 0, 94, 61, width, 5);
        }
        int cookingTime = recipe.getCookingTime(ClibanoFireType.FIRE);
        if (cookingTime > 0) {
            Component time = Component.translatable("gui.jei.category.smelting.time.seconds", cookingTime / 20);
            Font font = Minecraft.getInstance().font;
            graphics.drawString(font, time, WIDTH - font.width(time) - 2, 79, 0xFF808080, false);
        }
    }
}
