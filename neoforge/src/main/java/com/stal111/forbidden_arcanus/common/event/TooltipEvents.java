package com.stal111.forbidden_arcanus.common.event;

import com.stal111.forbidden_arcanus.common.block.HephaestusForgeBlock;
import com.stal111.forbidden_arcanus.common.block.entity.forge.HephaestusForgeTier;
import com.stal111.forbidden_arcanus.common.block.properties.ModBlockStateProperties;
import com.stal111.forbidden_arcanus.common.inventory.wand.WandDeskMenu;
import com.stal111.forbidden_arcanus.common.item.wand.WandMaterial;
import com.stal111.forbidden_arcanus.core.init.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.component.TooltipDisplay;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.List;

/**
 * @author stal111
 * @since 2023-02-19
 */
public class TooltipEvents {

    @SubscribeEvent
    public void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        List<Component> tooltip = event.getToolTip();
        boolean advanced = event.getFlags().isAdvanced();
        TooltipDisplay tooltipDisplay = stack.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT);

        stack.addToTooltip(ModDataComponents.ITEM_MODIFIER.get(), Holder::value, event.getContext(), tooltipDisplay, component -> this.expandTooltip(advanced, tooltip, component), event.getFlags());
        stack.addToTooltip(ModDataComponents.ENHANCER.get(), Holder::value, event.getContext(), tooltipDisplay, component -> this.expandTooltip(advanced, tooltip, component), event.getFlags());
        stack.addToTooltip(ModDataComponents.ESSENCE_VALUE, event.getContext(), tooltipDisplay, component -> this.expandTooltip(advanced, tooltip, component), event.getFlags());
        stack.addToTooltip(ModDataComponents.ESSENCE_STORAGE, event.getContext(), tooltipDisplay, component -> this.expandTooltip(advanced, tooltip, component), event.getFlags());
        stack.addToTooltip(ModDataComponents.STORED_ENTITY, event.getContext(), tooltipDisplay, component -> this.expandTooltip(advanced, tooltip, component), event.getFlags());
        stack.addToTooltip(ModDataComponents.ESSENCE_COST, event.getContext(), tooltipDisplay, component -> this.expandTooltip(advanced, tooltip, component), event.getFlags());

        Holder<WandMaterial> materialHolder = stack.get(ModDataComponents.PROVIDES_WAND_MATERIAL);

        if (materialHolder != null && event.getEntity() != null && event.getEntity().containerMenu instanceof WandDeskMenu) {
            materialHolder.value().addToTooltip(event.getContext(), component -> this.expandTooltip(advanced, tooltip, component), event.getFlags(), stack.getComponents());
        }

        HephaestusForgeTier tier = stack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY).get(ModBlockStateProperties.FORGE_TIER);

        if (tier != null) {
            this.expandTooltip(advanced, tooltip, Component.translatable(HephaestusForgeBlock.TIER_ID, tier.getAsInt()).withStyle(ChatFormatting.GRAY));
        }
    }

    private void expandTooltip(boolean advanced, List<Component> tooltip, Component addition) {
        if (advanced) {
            tooltip.add(tooltip.size() - 2, addition);
        } else {
            tooltip.add(addition);
        }
    }
}
