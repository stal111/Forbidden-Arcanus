package com.stal111.forbidden_arcanus.common.integration;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.client.gui.components.clibano.MaterialSlot;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MoltenMaterial;
import com.stal111.forbidden_arcanus.common.item.crafting.ClibanoAlloyingRecipe;
import com.stal111.forbidden_arcanus.core.init.ModBlocks;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ClibanoAlloyingCategory implements IRecipeCategory<ClibanoAlloyingRecipe> {

    private static final ResourceLocation TEXTURE = ForbiddenArcanus.location("textures/gui/jei/clibano_alloying.png");
    private static final ResourceLocation FULLNESS = ForbiddenArcanus.location("container/clibano/material_fullness");
    private static final int WIDTH = 150;
    private static final int HEIGHT = 118;

    private final IDrawable background;
    private final IDrawable icon;
    private final IDrawableAnimated arrow;

    public ClibanoAlloyingCategory(IGuiHelper guiHelper) {
        this.background = guiHelper.createDrawable(TEXTURE, 0, 0, WIDTH, HEIGHT);
        this.icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(ModBlocks.CLIBANO_CORE.get()));
        this.arrow = guiHelper.createAnimatedDrawable(guiHelper.createDrawable(TEXTURE, 150, 5, 10, 13), 20, IDrawableAnimated.StartDirection.TOP, false);
    }

    @Override
    public @NotNull RecipeType<ClibanoAlloyingRecipe> getRecipeType() {
        return ForbiddenArcanusJEIPlugin.CLIBANO_ALLOYING;
    }

    @Override
    public @org.jetbrains.annotations.Nullable ResourceLocation getRegistryName(@NotNull ClibanoAlloyingRecipe recipe) {
        var level = net.minecraft.client.Minecraft.getInstance().level;
        if (level == null) {
            return null;
        }
        return level.getRecipeManager().getAllRecipesFor(com.stal111.forbidden_arcanus.core.init.ModRecipeTypes.CLIBANO_ALLOYING.get()).stream()
                .filter(holder -> holder.value() == recipe).map(net.minecraft.world.item.crafting.RecipeHolder::id).findFirst().orElse(null);
    }

    @Override
    public @NotNull Component getTitle() {
        return Component.translatable("jei.forbidden_arcanus.category.clibano_alloying");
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
    public void setRecipe(@NotNull IRecipeLayoutBuilder builder, @NotNull ClibanoAlloyingRecipe recipe, @NotNull IFocusGroup focuses) {
        for (int i = 0; i < recipe.requiredMaterials().size(); i++) {
            MoltenMaterial material = recipe.requiredMaterials().get(i);
            builder.addSlot(RecipeIngredientRole.INPUT, 10 + 26 * (i % 4), 12 + 38 * (i / 4)).addItemStack(material.type().value().createResult())
                    .addRichTooltipCallback((view, tooltip) -> {
                        tooltip.clear();
                        tooltip.add(MaterialSlot.getAmountComponent(material));
                    });
        }
        builder.addSlot(RecipeIngredientRole.OUTPUT, 121, 51).addItemStack(recipe.result());
    }

    @Override
    public void draw(@NotNull ClibanoAlloyingRecipe recipe, @NotNull IRecipeSlotsView recipeSlotsView, @NotNull GuiGraphics graphics, double mouseX, double mouseY) {
        this.background.draw(graphics);
        this.arrow.draw(graphics, 124, 33);
        for (int i = 0; i < recipe.requiredMaterials().size(); i++) {
            int width = Mth.ceil(recipe.requiredMaterials().get(i).getFullnessPercentage() * 20.0F);
            if (width > 0) {
                graphics.blitSprite(FULLNESS, 20, 5, 0, 0, 8 + 26 * (i % 4), 35 + 38 * (i / 4), width, 5);
            }
        }
    }
}
