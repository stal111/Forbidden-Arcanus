package com.stal111.forbidden_arcanus.common.item;

import net.minecraft.core.Direction;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class CandelabraItem extends StandingAndWallBlockItem {

    private final Supplier<? extends Block> hanging;

    public CandelabraItem(Block standing, Block wall, Supplier<? extends Block> hanging, Properties properties) {
        super(standing, wall, properties, Direction.DOWN);
        this.hanging = hanging;
    }

    @Override
    protected @Nullable BlockState getPlacementState(BlockPlaceContext context) {
        if (context.getClickedFace() == Direction.DOWN) {
            BlockState state = this.hanging.get().getStateForPlacement(context);
            if (state != null && this.canPlace(context, state)) {
                return state;
            }
        }
        return super.getPlacementState(context);
    }

    @Override
    public void registerBlocks(java.util.Map<Block, net.minecraft.world.item.Item> blockToItemMap, net.minecraft.world.item.Item item) {
        super.registerBlocks(blockToItemMap, item);
        blockToItemMap.put(this.hanging.get(), item);
    }
}
