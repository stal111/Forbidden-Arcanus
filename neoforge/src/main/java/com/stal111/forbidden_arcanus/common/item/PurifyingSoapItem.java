package com.stal111.forbidden_arcanus.common.item;

import com.stal111.forbidden_arcanus.core.init.ModItems;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class PurifyingSoapItem extends Item {

    public PurifyingSoapItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean onEntityItemUpdate(@NotNull ItemStack stack, @NotNull ItemEntity entity) {
        if (!entity.level().isClientSide() && canGetWet(entity)) {
            entity.setItem(stack.transmuteCopy(ModItems.WET_PURIFYING_SOAP.get(), stack.getCount()));
        }
        return false;
    }

    @Override
    public void inventoryTick(@NotNull ItemStack stack, @NotNull Level level, @NotNull Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide() && entity instanceof Player player && canGetWet(player)) {
            replaceInInventory(player, stack, stack.transmuteCopy(ModItems.WET_PURIFYING_SOAP.get(), stack.getCount()));
        }
    }

    private static boolean canGetWet(Entity entity) {
        return entity.isInWaterRainOrBubble() && !entity.level().dimensionType().ultraWarm();
    }

    static void replaceInInventory(Player player, ItemStack stack, ItemStack replacement) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i) == stack) {
                player.getInventory().setItem(i, replacement);
                return;
            }
        }
    }
}
