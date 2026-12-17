package com.stal111.forbidden_arcanus.common.network.clientbound;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.client.ClientPayloadHandler;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MoltenMaterial;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record InsertMoltenMaterialPayload(BlockPos pos, MoltenMaterial material) implements CustomPacketPayload {

    public static final Type<InsertMoltenMaterialPayload> TYPE = new Type<>(ForbiddenArcanus.location("insert_molten_material"));
    public static final StreamCodec<RegistryFriendlyByteBuf, InsertMoltenMaterialPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, InsertMoltenMaterialPayload::pos,
            MoltenMaterial.STREAM_CODEC, InsertMoltenMaterialPayload::material,
            InsertMoltenMaterialPayload::new
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext context) {
        ClientPayloadHandler.getInstance().handle(this, context);
    }
}
