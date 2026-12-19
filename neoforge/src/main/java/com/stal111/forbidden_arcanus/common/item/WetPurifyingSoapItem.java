package com.stal111.forbidden_arcanus.common.item;

import com.stal111.forbidden_arcanus.core.init.ModDataComponents;
import com.stal111.forbidden_arcanus.core.init.ModItems;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

public class WetPurifyingSoapItem extends Item {

    public static final int DRY_TIME = 3600;
    private static final double CONSUME_CHANCE = 0.65D;

    public WetPurifyingSoapItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean onEntityItemUpdate(@NotNull ItemStack stack, @NotNull ItemEntity entity) {
        if (!entity.level().isClientSide()) {
            tickDrying(stack, entity, dried -> entity.setItem(dried));
        }
        return false;
    }

    @Override
    public void inventoryTick(@NotNull ItemStack stack, @NotNull Level level, @NotNull Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide() && entity instanceof Player player) {
            tickDrying(stack, player, dried -> PurifyingSoapItem.replaceInInventory(player, stack, dried));
        }
    }

    private static void tickDrying(ItemStack stack, Entity holder, Consumer<ItemStack> replace) {
        long time = holder.level().getGameTime();

        if (holder.level().dimensionType().ultraWarm()) {
            replace.accept(dry(stack));
            return;
        }
        Long driesAt = stack.get(ModDataComponents.DRIES_AT);

        if (holder.isInWaterRainOrBubble()) {
            if (driesAt == null || driesAt - time < DRY_TIME - 100) {
                stack.set(ModDataComponents.DRIES_AT, time + DRY_TIME);
            }
        } else if (driesAt == null) {
            stack.set(ModDataComponents.DRIES_AT, time + DRY_TIME);
        } else if (time >= driesAt) {
            replace.accept(dry(stack));
        }
    }

    private static ItemStack dry(ItemStack stack) {
        ItemStack dried = stack.transmuteCopy(ModItems.PURIFYING_SOAP.get(), stack.getCount());
        dried.remove(ModDataComponents.DRIES_AT);
        return dried;
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide()) {
            player.removeAllEffects();
            if (level.getRandom().nextDouble() < CONSUME_CHANCE) {
                stack.consume(1, player);
            }
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
