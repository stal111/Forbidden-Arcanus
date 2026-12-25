package com.stal111.forbidden_arcanus.client.event;

import com.stal111.forbidden_arcanus.common.item.modifier.AreaMiningBlockBreaker;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

/**
 * @author stal111
 * @since 2022-08-13
 */
@EventBusSubscriber(value = Dist.CLIENT)
public class ClientPlayerEvents {

    @SubscribeEvent
    public static void onClientLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        AreaMiningBlockBreaker.clearClient();
    }

    @SubscribeEvent
    public static void onClientPlayerClone(ClientPlayerNetworkEvent.Clone event) {
        AreaMiningBlockBreaker.clearClient();
    }
}
