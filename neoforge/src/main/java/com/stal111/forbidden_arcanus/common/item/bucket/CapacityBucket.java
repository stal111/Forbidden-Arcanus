package com.stal111.forbidden_arcanus.common.item.bucket;

import com.stal111.forbidden_arcanus.core.init.ModDataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;

/**
 * @author stal111
 * @since 15.12.2023
 */
public interface CapacityBucket {

    default int getCapacity(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.BUCKET_CAPACITY, 0);
    }

    BucketFamily getFamily();

    default Item getEmptyBucket() {
        return this.getFamily().fluidBuckets().get(Fluids.EMPTY).get();
    }

    @Nullable
    default Item getFilledBucket(Fluid fluid) {
        if (!this.getFamily().fluidBuckets().containsKey(fluid)) {
            return null;
        }
        return this.getFamily().fluidBuckets().get(fluid).get();
    }

    default Item getMilkBucket() {
        return this.getFamily().milkBucket().get();
    }

    default int getFullness(ItemStack stack) {
       return Math.max(1, stack.getOrDefault(ModDataComponents.STORED_FLUID_AMOUNT, 1));
    }

    default ItemStack setFullness(ItemStack stack, int fullness) {
        if (fullness <= 0) {
            return this.getEmptyBucket().getDefaultInstance();
        }

        stack.set(ModDataComponents.STORED_FLUID_AMOUNT, Mth.clamp(fullness, 1, this.getCapacity(stack)));

        return stack;
    }

    default boolean isFull(ItemStack stack) {
        if (this.getCapacity(stack) == 0) {
            return false;
        }
        return this.getFullness(stack) >= this.getCapacity(stack);
    }

    default ItemStack useOnce(ItemStack stack, net.minecraft.world.entity.LivingEntity entity) {
        if (entity instanceof net.minecraft.world.entity.player.Player player && player.getAbilities().instabuild) {
            return stack;
        }
        int left = this.getFullness(stack) - 1;
        if (left > 0) {
            stack.set(ModDataComponents.STORED_FLUID_AMOUNT, left);
            return stack;
        }
        ItemStack empty = this.emptyCopy(stack);
        stack.shrink(1);
        if (stack.isEmpty()) {
            return empty;
        }
        if (entity instanceof net.minecraft.world.entity.player.Player player && !player.getInventory().add(empty)) {
            player.drop(empty, false);
        }
        return stack;
    }

    default ItemStack emptyCopy(ItemStack stack) {
        ItemStack empty = stack.transmuteCopy(this.getEmptyBucket(), 1);
        empty.remove(ModDataComponents.STORED_FLUID_AMOUNT);
        empty.remove(ModDataComponents.BUCKET_CAPACITY);
        empty.remove(net.minecraft.core.component.DataComponents.BUCKET_ENTITY_DATA);
        empty.remove(net.minecraft.core.component.DataComponents.SUSPICIOUS_STEW_EFFECTS);
        return empty;
    }
}
