package com.stal111.forbidden_arcanus.core.init.other;

import com.stal111.forbidden_arcanus.common.block.CarveEdelwoodLogStateProvider;
import com.stal111.forbidden_arcanus.core.init.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.sounds.SoundEvents;
import net.valhelsia.valhelsia_core.api.common.helper.BlockTransformHelper;

import java.util.Arrays;
import java.util.List;

public class ModBlockTransformers {

    public static void register() {
        BlockTransformHelper.registerStripping(ModBlocks.AURUM_LOG.get(), ModBlocks.STRIPPED_AURUM_LOG.get());
        BlockTransformHelper.registerStripping(ModBlocks.AURUM_WOOD.get(), ModBlocks.STRIPPED_AURUM_WOOD.get());

        for (Direction face : Direction.values()) {
            List<Direction> disallowedFaces = Arrays.stream(Direction.values())
                    .filter(direction -> direction != face)
                    .toList();

            BlockTransformHelper.registerAxe(
                    BlockTransformer.BlockTransformData.builder(new CarveEdelwoodLogStateProvider(face))
                            .sound(SoundEvents.AXE_STRIP)
                            .disallowedFaces(disallowedFaces)
                            .build()
            );
        }
    }
}
