package com.stal111.forbidden_arcanus.common.item;

import com.stal111.forbidden_arcanus.common.essence.EssenceHelper;
import com.stal111.forbidden_arcanus.core.init.ModBlocks;
import com.stal111.forbidden_arcanus.core.init.ModDataComponents;
import com.stal111.forbidden_arcanus.core.init.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class EctoplasmExtractorItem extends Item {

    public static final int USE_DURATION = 35;
    private static final int ECTOPLASM_AMOUNT = 21;

    public EctoplasmExtractorItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull InteractionResult useOn(@NotNull UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || !this.canExtract(context.getItemInHand())) {
            return InteractionResult.PASS;
        }
        if (this.isValidBlock(context.getLevel(), context.getClickedPos(), player)) {
            player.startUsingItem(context.getHand());
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    @Override
    public @NotNull UseAnim getUseAnimation(@NotNull ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public int getUseDuration(@NotNull ItemStack stack, @NotNull LivingEntity entity) {
        return USE_DURATION;
    }

    @Override
    public void onUseTick(@NotNull Level level, @NotNull LivingEntity livingEntity, @NotNull ItemStack stack, int remainingUseDuration) {
        BlockPos pos = this.getTargetedValidBlock(level, livingEntity);
        if (pos == null || !this.canExtract(stack)) {
            livingEntity.stopUsingItem();
            return;
        }
        int elapsedTicks = USE_DURATION - remainingUseDuration + 1;
        if (elapsedTicks % 10 == 5) {
            level.levelEvent(livingEntity instanceof Player player ? player : null, 2001, pos, Block.getId(Blocks.SOUL_SAND.defaultBlockState()));
        }
    }

    @Override
    public @NotNull ItemStack finishUsingItem(@NotNull ItemStack stack, @NotNull Level level, @NotNull LivingEntity livingEntity) {
        BlockPos pos = this.getTargetedValidBlock(level, livingEntity);
        if (pos != null && this.canExtract(stack)) {
            for (int i = 0; i < 4; i++) {
                level.addParticle(ModParticles.SOUL.get(), pos.getX() + level.getRandom().nextFloat(), pos.getY() + 1, pos.getZ() + level.getRandom().nextFloat(), 1, 1, 1);
            }
            EssenceHelper.getEssenceStorage(stack).ifPresent(storage -> storage.addEssence(stack, ECTOPLASM_AMOUNT));
            if (!level.isClientSide()) {
                level.setBlockAndUpdate(pos, ModBlocks.SOULLESS_SAND.get().defaultBlockState());
                if (livingEntity instanceof Player player) {
                    player.awardStat(Stats.ITEM_USED.get(this));
                }
            }
        }
        return stack;
    }

    @Override
    public @NotNull InteractionResult interactLivingEntity(@NotNull ItemStack stack, @NotNull Player player, @NotNull LivingEntity target, @NotNull net.minecraft.world.InteractionHand hand) {
        if (!(target instanceof com.stal111.forbidden_arcanus.common.entity.lostsoul.AbstractLostSoul) || !this.canExtract(stack)) {
            return InteractionResult.PASS;
        }
        Level level = player.level();
        if (!level.isClientSide()) {
            int amount = target instanceof com.stal111.forbidden_arcanus.common.entity.lostsoul.EnchantedLostSoul ? ECTOPLASM_AMOUNT * 5 : ECTOPLASM_AMOUNT;
            ItemStack held = player.getItemInHand(hand);
            EssenceHelper.getEssenceStorage(held).ifPresent(storage -> storage.addEssence(held, amount));
            if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                serverLevel.sendParticles(ModParticles.SOUL.get(), target.getX(), target.getY() + 0.3D, target.getZ(), 6, 0.2D, 0.2D, 0.2D, 0.02D);
            }
            level.playSound(null, target.blockPosition(), net.minecraft.sounds.SoundEvents.SOUL_ESCAPE.value(), net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 1.0F);
            target.discard();
            player.awardStat(Stats.ITEM_USED.get(this));
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    private boolean canExtract(ItemStack stack) {
        return EssenceHelper.getEssenceStorage(stack).map(storage -> !storage.isFull()).orElse(false);
    }

    private @Nullable BlockPos getTargetedValidBlock(Level level, LivingEntity livingEntity) {
        HitResult hitResult = ProjectileUtil.getHitResultOnViewVector(livingEntity, entity -> !entity.isSpectator() && entity.isPickable(), livingEntity.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE));
        if (hitResult.getType() == HitResult.Type.BLOCK && hitResult instanceof BlockHitResult blockHitResult && this.isValidBlock(level, blockHitResult.getBlockPos(), livingEntity)) {
            return blockHitResult.getBlockPos();
        }
        return null;
    }

    private boolean isValidBlock(Level level, BlockPos pos, LivingEntity livingEntity) {
        return (!(livingEntity instanceof Player player) || level.mayInteract(player, pos)) && level.getBlockState(pos).is(Blocks.SOUL_SAND);
    }
}
