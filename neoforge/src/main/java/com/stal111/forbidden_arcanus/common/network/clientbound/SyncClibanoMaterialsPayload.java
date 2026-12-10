package com.stal111.forbidden_arcanus.common.network.clientbound;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.client.ClientPayloadHandler;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MaterialStorage;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SyncClibanoMaterialsPayload(int containerId, MaterialStorage materials) implements CustomPacketPayload {

    public static final Type<SyncClibanoMaterialsPayload> TYPE = new Type<>(ForbiddenArcanus.identifier("sync_clibano_materials"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncClibanoMaterialsPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            SyncClibanoMaterialsPayload::containerId,
            MaterialStorage.STREAM_CODEC,
            SyncClibanoMaterialsPayload::materials,
            SyncClibanoMaterialsPayload::new
    );

    public void handle(IPayloadContext context) {
        ClientPayloadHandler.getInstance().handle(this, context);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
