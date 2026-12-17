package com.stal111.forbidden_arcanus.common.item.bucket;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SuspiciousStewItem;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class EdelwoodSuspiciousStewBucketItem extends SuspiciousStewItem implements CapacityBucket {

    private final BucketFamily family;

    public EdelwoodSuspiciousStewBucketItem(BucketFamily family, Properties properties) {
        super(properties);
        this.family = family;
    }

    @Override
    public BucketFamily getFamily() {
        return this.family;
    }

    @Override
    public @NotNull ItemStack finishUsingItem(@NotNull ItemStack stack, @NotNull Level level, @NotNull LivingEntity entity) {
        super.finishUsingItem(stack.copy(), level, entity);
        if (entity instanceof Player player && player.getAbilities().instabuild) {
            return stack;
        }
        ItemStack empty = this.emptyCopy(stack);
        stack.shrink(1);
        if (stack.isEmpty()) {
            return empty;
        }
        if (entity instanceof Player player && !player.getInventory().add(empty)) {
            player.drop(empty, false);
        }
        return stack;
    }

    @Override
    public boolean hasCraftingRemainingItem(@NotNull ItemStack stack) {
        return true;
    }

    @Override
    public @NotNull ItemStack getCraftingRemainingItem(@NotNull ItemStack stack) {
        return this.emptyCopy(stack);
    }
}
