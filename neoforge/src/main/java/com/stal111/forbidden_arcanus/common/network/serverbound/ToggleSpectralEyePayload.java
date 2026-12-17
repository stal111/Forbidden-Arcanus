package com.stal111.forbidden_arcanus.common.network.serverbound;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.common.item.SpectralEyeAmuletItem;
import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record ToggleSpectralEyePayload() implements CustomPacketPayload {

    public static final ToggleSpectralEyePayload INSTANCE = new ToggleSpectralEyePayload();
    public static final Type<ToggleSpectralEyePayload> TYPE = new Type<>(ForbiddenArcanus.location("toggle_spectral_eye"));
    public static final StreamCodec<ByteBuf, ToggleSpectralEyePayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    public void handle(IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            ItemStack amulet = SpectralEyeAmuletItem.findAmulet(player);
            if (amulet.isEmpty()) {
                player.displayClientMessage(Component.translatable("message.forbidden_arcanus.spectral_eye.missing").withStyle(ChatFormatting.GRAY), true);
                return;
            }
            boolean active = SpectralEyeAmuletItem.toggle(amulet, player);
            player.displayClientMessage(Component.translatable("message.forbidden_arcanus.spectral_eye." + (active ? "on" : "off")).withStyle(active ? ChatFormatting.GREEN : ChatFormatting.GRAY), true);
        });
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
