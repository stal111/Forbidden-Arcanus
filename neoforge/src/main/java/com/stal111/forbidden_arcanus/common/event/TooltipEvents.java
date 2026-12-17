package com.stal111.forbidden_arcanus.common.event;

import com.stal111.forbidden_arcanus.common.essence.EssenceHelper;
import com.stal111.forbidden_arcanus.common.item.enhancer.EnhancerHelper;
import com.stal111.forbidden_arcanus.common.item.enhancer.EnhancerTarget;
import com.stal111.forbidden_arcanus.common.inventory.wand.WandDeskMenu;
import com.stal111.forbidden_arcanus.common.item.wand.WandMaterial;
import com.stal111.forbidden_arcanus.core.init.ModDataComponents;
import com.stal111.forbidden_arcanus.core.registry.FARegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.List;
import java.util.Map;

/**
 * @author stal111
 * @since 2023-02-19
 */
public class TooltipEvents {

    private static final ChatFormatting DESCRIPTION_FORMAT = ChatFormatting.BLUE;
    private static final Component ENHANCER_COMPONENT = Component.translatable("item.forbidden_arcanus.enhancer").withStyle(ChatFormatting.GOLD);

    @SubscribeEvent
    public void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        List<Component> tooltip = event.getToolTip();
        boolean advanced = event.getFlags().isAdvanced();

        EssenceHelper.getEssenceStorage(stack).ifPresent(essenceStorage -> {
            if (essenceStorage.showInTooltip()) {
                essenceStorage.addToTooltip(event.getContext(), component -> this.expandTooltip(advanced, tooltip, essenceStorage.value().type().getComponent().copy().withStyle(ChatFormatting.GRAY).append(component)), event.getFlags());
            }
        });

        HolderLookup.Provider registries = event.getContext().registries();

        if (registries == null) {
            return;
        }

        ResourceKey<WandMaterial> materialKey = stack.get(ModDataComponents.PROVIDES_WAND_MATERIAL);
        if (materialKey != null && event.getEntity() != null && event.getEntity().containerMenu instanceof WandDeskMenu) {
            registries.lookup(FARegistries.WAND_MATERIAL).flatMap(lookup -> lookup.get(materialKey)).ifPresent(holder -> {
                WandMaterial material = holder.value();
                this.expandTooltip(advanced, tooltip, Component.translatable("item.forbidden_arcanus.wand_material.info", Component.translatable("wand_part.forbidden_arcanus." + material.wandPart().getSerializedName())).withStyle(ChatFormatting.BLUE));
                this.addStat(advanced, tooltip, "damage", material.stats().damage());
                this.addStat(advanced, tooltip, "projectile_speed", material.stats().projectileSpeed());
                this.addStat(advanced, tooltip, "accuracy", material.stats().accuracy());
            });
        }

        EnhancerHelper.getEnhancer(registries, stack).ifPresent(definition -> {
            this.expandTooltip(advanced, tooltip, ENHANCER_COMPONENT);
            this.expandTooltip(advanced, tooltip, CommonComponents.EMPTY);

            for (Map.Entry<EnhancerTarget, Component> test : definition.description().entrySet()) {
                this.expandTooltip(advanced, tooltip, test.getKey().getTitle());
                this.expandTooltip(advanced, tooltip, Component.literal(" ").append(test.getValue()).withStyle(DESCRIPTION_FORMAT));
            }
        });
    }

    private void addStat(boolean advanced, List<Component> tooltip, String stat, float value) {
        if (value != 0.0F) {
            this.expandTooltip(advanced, tooltip, Component.translatable("item.forbidden_arcanus.wand_material." + stat, String.format(java.util.Locale.ROOT, "%+.1f", value)).withStyle(value > 0.0F ? ChatFormatting.DARK_GREEN : ChatFormatting.RED));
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
