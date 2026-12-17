package com.stal111.forbidden_arcanus.client.gui.components.clibano;

import com.mojang.datafixers.util.Either;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MoltenMaterialType;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.SelectedSlotState;
import com.stal111.forbidden_arcanus.common.network.serverbound.ToggleSlotPayload;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

public abstract class AbstractClibanoSlot extends AbstractButton {

    private final SelectedSlotState selectedSlotState;
    private final WidgetSprites sprites;

    public AbstractClibanoSlot(int x, int y, Component message, SelectedSlotState selectedSlotState, WidgetSprites sprites) {
        super(x, y, 24, 36, message);
        this.selectedSlotState = selectedSlotState;
        this.sprites = sprites;
    }

    protected abstract Either<Holder<MoltenMaterialType>, ResourceLocation> getSlotContent();

    protected abstract boolean isSelected(Either<Holder<MoltenMaterialType>, ResourceLocation> either);

    public ResourceLocation getSprite() {
        boolean selected = this.selectedSlotState.getSelected().map(this::isSelected).orElse(false);
        return this.sprites.get(selected, this.isHoveredOrFocused());
    }

    @Override
    public void onPress() {
        this.selectedSlotState.toggleSlot(this.getSlotContent());
        PacketDistributor.sendToServer(new ToggleSlotPayload(this.selectedSlotState));
    }

    @Override
    protected void updateWidgetNarration(@NotNull NarrationElementOutput output) {
    }

    protected static void showTooltip(java.util.List<net.minecraft.network.chat.Component> lines) {
        net.minecraft.client.gui.screens.Screen screen = net.minecraft.client.Minecraft.getInstance().screen;
        if (screen != null) {
            screen.setTooltipForNextRenderPass(lines.stream().map(net.minecraft.network.chat.Component::getVisualOrderText).toList());
        }
    }
}
