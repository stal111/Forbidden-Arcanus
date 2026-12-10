package com.stal111.forbidden_arcanus.core.init.other;

import com.stal111.forbidden_arcanus.core.init.ModBlocks;
import net.valhelsia.valhelsia_core.api.common.helper.BlockTransformHelper;

public class ModBlockTransformers {

    public static void register() {
        BlockTransformHelper.registerStripping(ModBlocks.AURUM_LOG.get(), ModBlocks.STRIPPED_AURUM_LOG.get());
        BlockTransformHelper.registerStripping(ModBlocks.AURUM_WOOD.get(), ModBlocks.STRIPPED_AURUM_WOOD.get());
    }
}
