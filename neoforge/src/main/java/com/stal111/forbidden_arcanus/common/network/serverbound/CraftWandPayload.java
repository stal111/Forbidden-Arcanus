package com.stal111.forbidden_arcanus.common.network.serverbound;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.common.inventory.wand.WandDeskMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record CraftWandPayload() implements CustomPacketPayload {

    public static final CraftWandPayload INSTANCE = new CraftWandPayload();
    public static final Type<CraftWandPayload> TYPE = new Type<>(ForbiddenArcanus.location("craft_wand"));
    public static final StreamCodec<ByteBuf, CraftWandPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player().containerMenu instanceof WandDeskMenu menu) {
                menu.craftWand();
            }
        });
    }
}
