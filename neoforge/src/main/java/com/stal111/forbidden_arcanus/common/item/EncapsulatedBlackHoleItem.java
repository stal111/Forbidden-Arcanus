package com.stal111.forbidden_arcanus.common.item;

import com.stal111.forbidden_arcanus.core.init.ModItems;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

public class EncapsulatedBlackHoleItem extends BlockItem {

    public EncapsulatedBlackHoleItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public @NotNull InteractionResult useOn(@NotNull UseOnContext context) {
        Player player = context.getPlayer();
        InteractionResult result = super.useOn(context);
        if (result.consumesAction() && player != null && !player.hasInfiniteMaterials()) {
            ItemStack capsule = new ItemStack(ModItems.CONTAINMENT_CAPSULE.get());
            if (context.getItemInHand().isEmpty()) {
                player.setItemInHand(context.getHand(), capsule);
            } else if (!player.getInventory().add(capsule)) {
                player.drop(capsule, false);
            }
        }
        return result;
    }

    @Override
    public @NotNull String getDescriptionId() {
        return this.getOrCreateDescriptionId();
    }
}
