package com.stal111.forbidden_arcanus.common.network;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.common.network.clientbound.*;
import com.stal111.forbidden_arcanus.common.network.serverbound.CraftWandPayload;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * @author stal111
 * @since 02.03.2024
 */
public class NetworkEvents {

    @SubscribeEvent
    private void registerPackets(RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar(ForbiddenArcanus.MOD_ID).versioned("1.0");

        registrar.playToClient(com.stal111.forbidden_arcanus.common.network.clientbound.InsertMoltenMaterialPayload.TYPE, com.stal111.forbidden_arcanus.common.network.clientbound.InsertMoltenMaterialPayload.STREAM_CODEC, com.stal111.forbidden_arcanus.common.network.clientbound.InsertMoltenMaterialPayload::handle);
        registrar.playToServer(CraftWandPayload.TYPE, CraftWandPayload.STREAM_CODEC, (payload, context) -> payload.handle(context));
        registrar.playToServer(com.stal111.forbidden_arcanus.common.network.serverbound.ToggleSlotPayload.TYPE, com.stal111.forbidden_arcanus.common.network.serverbound.ToggleSlotPayload.STREAM_CODEC, com.stal111.forbidden_arcanus.common.network.serverbound.ToggleSlotPayload::handle);
        registrar.playToClient(TransformPedestalPayload.TYPE, TransformPedestalPayload.STREAM_CODEC, TransformPedestalPayload::handle);
        registrar.playToClient(SpawnParticlePayload.TYPE, SpawnParticlePayload.STREAM_CODEC, SpawnParticlePayload::handle);
        registrar.playToClient(UpdateEssencePayload.TYPE, UpdateEssencePayload.STREAM_CODEC, UpdateEssencePayload::handle);
        registrar.playToServer(com.stal111.forbidden_arcanus.common.network.serverbound.ToggleSpectralEyePayload.TYPE, com.stal111.forbidden_arcanus.common.network.serverbound.ToggleSpectralEyePayload.STREAM_CODEC, com.stal111.forbidden_arcanus.common.network.serverbound.ToggleSpectralEyePayload::handle);
        registrar.playToClient(AdvancedBlockEventPayload.TYPE, AdvancedBlockEventPayload.STREAM_CODEC, AdvancedBlockEventPayload::handle);
    }
}
