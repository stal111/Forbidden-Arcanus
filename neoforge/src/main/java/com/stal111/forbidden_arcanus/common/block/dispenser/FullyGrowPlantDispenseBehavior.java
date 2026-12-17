package com.stal111.forbidden_arcanus.common.block.dispenser;

import com.mojang.serialization.MapCodec;
import com.stal111.forbidden_arcanus.common.item.ArcaneBoneMealItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;

public class FullyGrowPlantDispenseBehavior implements DispenseBehavior {

    public static final FullyGrowPlantDispenseBehavior INSTANCE = new FullyGrowPlantDispenseBehavior();
    public static final MapCodec<FullyGrowPlantDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);

    @Override
    public DispenseResult execute(BlockSource source, ItemStack dispensed) {
        ServerLevel level = source.level();
        BlockPos pos = source.pos().relative(source.state().getValue(DispenserBlock.FACING));

        if (ArcaneBoneMealItem.tryConvertFarmland(dispensed, level, pos, null)) {
            return DispenseResult.success(dispensed);
        }

        if (ArcaneBoneMealItem.applyBoneMeal(dispensed, level, pos, null) || BoneMealItem.growWaterPlant(dispensed, level, pos, null)) {
            ArcaneBoneMealItem.playGrowthEffects(level, pos);

            return DispenseResult.success(dispensed);
        }

        return DispenseResult.failure();
    }

    @Override
    public MapCodec<? extends DispenseBehavior> codec() {
        return MAP_CODEC;
    }
}
