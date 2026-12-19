package com.stal111.forbidden_arcanus.common.item.bucket;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.core.init.ModDataComponents;
import com.stal111.forbidden_arcanus.core.init.ModItems;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.animal.MushroomCow;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class EdelwoodBucketInteractions {

    private static final Map<Fluid, Set<EntityType<?>>> CATCHABLE = ImmutableMap.of(
            Fluids.EMPTY, ImmutableSet.of(EntityType.BAT, EntityType.SLIME, EntityType.MAGMA_CUBE, EntityType.CHICKEN, EntityType.BEE, EntityType.ALLAY),
            Fluids.WATER, ImmutableSet.of(EntityType.PUFFERFISH, EntityType.SALMON, EntityType.COD, EntityType.TROPICAL_FISH, EntityType.SQUID, EntityType.GLOW_SQUID, EntityType.AXOLOTL),
            Fluids.LAVA, ImmutableSet.of(EntityType.STRIDER)
    );

    private EdelwoodBucketInteractions() {
    }

    public static boolean onEntityInteract(Player player, InteractionHand hand, Entity entity) {
        ItemStack stack = player.getItemInHand(hand);

        if (!(stack.getItem() instanceof CapacityBucket bucket) || bucket.getFamily() != BucketFamily.EDELWOOD_BUCKET) {
            return false;
        }
        if (entity instanceof MushroomCow mooshroom && !mooshroom.isBaby() && milkMooshroom(player, hand, stack, bucket, mooshroom)) {
            return true;
        }
        return tryCatch(player, hand, stack, bucket, entity);
    }

    private static boolean tryCatch(Player player, InteractionHand hand, ItemStack stack, CapacityBucket bucket, Entity entity) {
        if (!(stack.getItem() instanceof CapacityBucketItem fluidBucket) || !entity.isAlive()) {
            return false;
        }
        Fluid fluid = fluidBucket.getFluid();

        if (!CATCHABLE.getOrDefault(fluid, Set.of()).contains(entity.getType())) {
            return false;
        }
        if (entity instanceof Slime slime && slime.getSize() > 1) {
            return false;
        }
        Optional<Item> mobBucket = BuiltInRegistries.ITEM.getOptional(ForbiddenArcanus.location("edelwood_" + BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath() + "_bucket"));

        if (mobBucket.isEmpty() || !(mobBucket.get() instanceof EdelwoodMobBucketItem)) {
            return false;
        }
        player.swing(hand);

        if (player.level().isClientSide()) {
            return true;
        }
        ItemStack result = stack.transmuteCopy(mobBucket.get(), 1);

        if (fluid == Fluids.EMPTY) {
            result.remove(ModDataComponents.STORED_FLUID_AMOUNT);
            result.remove(ModDataComponents.BUCKET_CAPACITY);
        } else {
            result.set(ModDataComponents.BUCKET_CAPACITY, bucket.getCapacity(stack));
            result.set(ModDataComponents.STORED_FLUID_AMOUNT, bucket.getFullness(stack));
        }

        SoundEvent sound = SoundEvents.BUCKET_FILL;
        if (entity instanceof Bucketable bucketable) {
            bucketable.saveToBucketTag(result);
            sound = bucketable.getPickupSound();
        } else if (entity.hasCustomName()) {
            result.set(DataComponents.CUSTOM_NAME, entity.getCustomName());
        }
        entity.playSound(sound, 1.0F, 1.0F);

        if (player instanceof ServerPlayer serverPlayer) {
            CriteriaTriggers.FILLED_BUCKET.trigger(serverPlayer, result);
        }
        player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, result, false));
        entity.discard();

        return true;
    }

    private static boolean milkMooshroom(Player player, InteractionHand hand, ItemStack stack, CapacityBucket bucket, MushroomCow mooshroom) {
        ItemStack result;
        SoundEvent sound = SoundEvents.MOOSHROOM_MILK;

        if (stack.is(ModItems.EDELWOOD_BUCKET.get())) {
            if (mooshroom.stewEffects != null) {
                result = stack.transmuteCopy(ModItems.EDELWOOD_SUSPICIOUS_STEW_BUCKET.get(), 1);
                result.set(DataComponents.SUSPICIOUS_STEW_EFFECTS, mooshroom.stewEffects);
                sound = SoundEvents.MOOSHROOM_MILK_SUSPICIOUSLY;
                if (!player.level().isClientSide()) {
                    mooshroom.stewEffects = null;
                }
            } else {
                result = stack.transmuteCopy(ModItems.EDELWOOD_MUSHROOM_STEW_BUCKET.get(), 1);
            }
            result = ItemUtils.createFilledResult(stack, player, result, false);
        } else if (stack.is(ModItems.EDELWOOD_MUSHROOM_STEW_BUCKET.get()) && !bucket.isFull(stack)) {
            result = bucket.setFullness(stack.copy(), bucket.getFullness(stack) + 1);
        } else {
            return false;
        }
        mooshroom.playSound(sound, 1.0F, 1.0F);
        player.swing(hand);

        if (!player.level().isClientSide()) {
            player.setItemInHand(hand, result);
        }
        return true;
    }
}
