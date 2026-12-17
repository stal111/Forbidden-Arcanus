package com.stal111.forbidden_arcanus.client.event;

import com.stal111.forbidden_arcanus.common.block.candelabra.AbstractCandelabraBlock;
import com.stal111.forbidden_arcanus.core.init.ModBlocks;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

/**
 * @author stal111
 * @since 2021-12-11
 */
@EventBusSubscriber(value = Dist.CLIENT)
public class ColorEvents {

    @SubscribeEvent
    public static void onRenderTooltipColor(RegisterColorHandlersEvent.Item event) {
    }

    @SubscribeEvent
    public static void onRegisterBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tintIndex) -> tintIndex == 0 && state.hasProperty(AbstractCandelabraBlock.COLOR) ? state.getValue(AbstractCandelabraBlock.COLOR).tint() : -1,
                ModBlocks.STONE_CANDELABRA.get(), ModBlocks.WALL_STONE_CANDELABRA.get(), ModBlocks.HANGING_STONE_CANDELABRA.get(),
                ModBlocks.IRON_CANDELABRA.get(), ModBlocks.WALL_IRON_CANDELABRA.get(), ModBlocks.HANGING_IRON_CANDELABRA.get(),
                ModBlocks.DEORUM_CANDELABRA.get(), ModBlocks.WALL_DEORUM_CANDELABRA.get(), ModBlocks.HANGING_DEORUM_CANDELABRA.get());
    }
}
