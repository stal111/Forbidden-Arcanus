package com.stal111.forbidden_arcanus.client.gui.components.clibano;

import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.SelectedOutput;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.SelectedSlotState;
import com.stal111.forbidden_arcanus.common.network.serverbound.ToggleSlotPayload;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

public abstract class AbstractClibanoSlot extends AbstractButton {

    private final SelectedSlotState selectedSlotState;
    private final WidgetSprites sprites;

    public AbstractClibanoSlot(int x, int y, Component message, SelectedSlotState selectedSlotState, WidgetSprites sprites) {
        super(x, y, 24, 36, message);
        this.selectedSlotState = selectedSlotState;
        this.sprites = sprites;
    }

    protected abstract SelectedOutput getSlotContent();

    public Identifier getSprite() {
        boolean isSelected = this.selectedSlotState.isSelected(this.getSlotContent());

        return this.sprites.get(isSelected, this.isHighlighted());
    }

    @Override
    public void onPress(InputWithModifiers input) {
        this.selectedSlotState.toggleSlot(this.getSlotContent());

        ClientPacketDistributor.sendToServer(new ToggleSlotPayload(this.selectedSlotState));
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {

    }
}
