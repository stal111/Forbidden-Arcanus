package com.stal111.forbidden_arcanus.common.item.bucket;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public class EdelwoodSoupBucketItem extends Item implements CapacityBucket {

    public static final int CAPACITY = 8;

    private final Supplier<? extends Item> soup;
    private final BucketFamily family;

    public EdelwoodSoupBucketItem(Supplier<? extends Item> soup, BucketFamily family, Properties properties) {
        super(properties);
        this.soup = soup;
        this.family = family;
    }

    public Item getSoup() {
        return this.soup.get();
    }

    @Override
    public BucketFamily getFamily() {
        return this.family;
    }

    @Override
    public @NotNull ItemStack finishUsingItem(@NotNull ItemStack stack, @NotNull Level level, @NotNull LivingEntity entity) {
        if (entity instanceof ServerPlayer player) {
            CriteriaTriggers.CONSUME_ITEM.trigger(player, stack);
            player.awardStat(Stats.ITEM_USED.get(this));
        }
        super.finishUsingItem(stack.copy(), level, entity);

        if (entity instanceof Player player && player.getAbilities().instabuild) {
            return stack;
        }
        int left = this.getFullness(stack) - 1;
        return left <= 0 ? this.emptyCopy(stack) : this.setFullness(stack, left);
    }

    @Override
    public boolean hasCraftingRemainingItem(@NotNull ItemStack stack) {
        return true;
    }

    @Override
    public @NotNull ItemStack getCraftingRemainingItem(@NotNull ItemStack stack) {
        int left = this.getFullness(stack) - 1;
        return left <= 0 ? this.emptyCopy(stack) : this.setFullness(stack.copy(), left);
    }
}
