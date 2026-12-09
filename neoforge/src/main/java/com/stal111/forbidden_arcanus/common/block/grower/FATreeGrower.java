package com.stal111.forbidden_arcanus.common.block.grower;

import com.stal111.forbidden_arcanus.common.world.feature.BuiltInFeatures;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.grower.TreeGrower;

/**
 * @author stal111
 * @since 17.01.2024
 */
public class FATreeGrower {

    public static final TreeGrower AURUM = new TreeGrower(
            "aurum",
            WeightedList.of(BuiltInFeatures.AURUM),
            WeightedList.of(),
            WeightedList.of(),
            BuiltInFeatures.AURUM
    );
}
