package com.stal111.forbidden_arcanus.client.gui.components.clibano;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.SelectedOutput;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.SelectedSlotState;
import com.stal111.forbidden_arcanus.common.item.crafting.ClibanoAlloyingRecipe;
import com.stal111.forbidden_arcanus.common.item.enhancer.EnhancerDefinition;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.core.HolderSet;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

public class AlloySlot extends AbstractClibanoSlot {

    private static final Identifier ALLOY_SLOT_SPRITE = ForbiddenArcanus.identifier("container/clibano/alloy_slot");
    private static final Identifier ALLOY_SLOT_SELECTED_SPRITE = ForbiddenArcanus.identifier("container/clibano/alloy_slot_selected");
    private static final Identifier ALLOY_SLOT_HIGHLIGHTED_SPRITE = ForbiddenArcanus.identifier("container/clibano/alloy_slot_highlighted");

    private static final MutableComponent ALLOY_REQUIREMENTS_TEXT = Component.translatable("container.forbidden_arcanus.clibano.alloy_requirements").withStyle(ChatFormatting.GRAY);

    private final RecipeHolder<ClibanoAlloyingRecipe> recipeHolder;
    private final ItemStack result;
    private final Supplier<HolderSet<EnhancerDefinition>> enhancersSupplier;

    public AlloySlot(RecipeHolder<ClibanoAlloyingRecipe> recipeHolder, int x, int y, Component message, SelectedSlotState selectedSlotState, Supplier<HolderSet<EnhancerDefinition>> enhancersSupplier) {
        super(x, y, message, selectedSlotState, new WidgetSprites(ALLOY_SLOT_SELECTED_SPRITE, ALLOY_SLOT_SPRITE, ALLOY_SLOT_SELECTED_SPRITE, ALLOY_SLOT_HIGHLIGHTED_SPRITE));
        this.recipeHolder = recipeHolder;
        this.result = recipeHolder.value().result().create();
        this.enhancersSupplier = enhancersSupplier;
    }

    @Override
    protected SelectedOutput getSlotContent() {
        return new SelectedOutput.Alloy(this.recipeHolder.id());
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics) {
        graphics.blitSprite(GuiPipeline.TEXTURED, this.getSprite(), this.getX(), this.getY(), this.width, this.height);
        graphics.fakeItem(this.result, this.getX() + 4, this.getY() + 4);

        if (this.isHovered()) {
            List<Component> components = new ArrayList<>();

            components.add(this.result.getItemName());
            components.add(ALLOY_REQUIREMENTS_TEXT);

            this.recipeHolder.value().requiredMaterials().stream()
                    .map(material -> CommonComponents.space().append(MaterialSlot.getAmountComponent(material).copy().withStyle(ChatFormatting.GRAY)))
                    .forEach(components::add);

            HolderSet<EnhancerDefinition> installedEnhancers = this.enhancersSupplier.get();

            this.recipeHolder.value().enhancers().stream()
                    .map(enhancer -> CommonComponents.space().append(
                            enhancer.value().displayItem().value().getDefaultInstance().getHoverName().copy().withStyle(installedEnhancers.contains(enhancer) ? ChatFormatting.GRAY : ChatFormatting.RED)
                    ))
                    .forEach(components::add);

            graphics.setTooltipForNextFrame(Minecraft.getInstance().font, components, Optional.empty(), graphics.mouseX(), graphics.mouseY());
        }
    }
}
