package com.stal111.forbidden_arcanus.common.block.entity.forge.tick;

import com.stal111.forbidden_arcanus.common.block.entity.TickEffect;
import com.stal111.forbidden_arcanus.common.block.entity.forge.HephaestusForgeServerData;
import com.stal111.forbidden_arcanus.common.block.entity.forge.HephaestusForgeSharedData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

public record ValidateRitualTickEffect(
        HephaestusForgeServerData serverData,
        HephaestusForgeSharedData sharedData
) implements TickEffect {

    @Override
    public void tick(ServerLevel level, BlockPos pos, BlockState state) {
        if (this.sharedData.getActiveRitualData().isPresent()) {
            return;
        }

        if (this.serverData.getEnhancerInventory().getEnhancers().size() == 0) {
            return;
        }

        if (this.sharedData.getMainSlotInventory().getStack().isEmpty() && this.sharedData.getValidRitual().isEmpty()) {
            return;
        }

        this.serverData.updateValidRitual(level, pos, this.sharedData);
    }

    @Override
    public int getTickInterval() {
        return 20;
    }
}
