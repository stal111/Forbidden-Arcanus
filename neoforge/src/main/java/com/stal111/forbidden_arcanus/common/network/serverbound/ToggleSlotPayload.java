package com.stal111.forbidden_arcanus.common.network.serverbound;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.SelectedSlotState;
import com.stal111.forbidden_arcanus.common.inventory.clibano.ClibanoMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record ToggleSlotPayload(SelectedSlotState state) implements CustomPacketPayload {

    public static final Type<ToggleSlotPayload> TYPE = new Type<>(ForbiddenArcanus.location("toggle_slot"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ToggleSlotPayload> STREAM_CODEC = SelectedSlotState.STREAM_CODEC.map(ToggleSlotPayload::new, ToggleSlotPayload::state);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player().containerMenu instanceof ClibanoMenu menu) {
                menu.getSelectedMaterialState().set(this.state.getSelected().orElse(null));
            }
        });
    }
}
