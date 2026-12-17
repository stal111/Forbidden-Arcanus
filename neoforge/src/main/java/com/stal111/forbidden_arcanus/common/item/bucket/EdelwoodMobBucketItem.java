package com.stal111.forbidden_arcanus.common.item.bucket;

import com.stal111.forbidden_arcanus.core.init.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.animal.TropicalFish;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

public class EdelwoodMobBucketItem extends Item implements CapacityBucket {

    private final Supplier<? extends EntityType<?>> entityType;
    private final Fluid fluid;
    private final BucketFamily family;
    @Nullable
    private final Supplier<SoundEvent> emptySound;

    public EdelwoodMobBucketItem(Supplier<? extends EntityType<?>> entityType, Fluid fluid, @Nullable Supplier<SoundEvent> emptySound, BucketFamily family, Properties properties) {
        super(properties);
        this.entityType = entityType;
        this.fluid = fluid;
        this.family = family;
        this.emptySound = emptySound;
    }

    public EntityType<?> getEntityType() {
        return this.entityType.get();
    }

    public Fluid getFluid() {
        return this.fluid;
    }

    @Override
    public BucketFamily getFamily() {
        return this.family;
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult hitResult = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);

        if (hitResult.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.pass(stack);
        }
        BlockPos pos = hitResult.getBlockPos();
        Direction direction = hitResult.getDirection();
        BlockPos relativePos = pos.relative(direction);

        if (!level.mayInteract(player, pos) || !player.mayUseItemAt(relativePos, direction, stack)) {
            return InteractionResultHolder.fail(stack);
        }

        BlockPos placePos;
        if (this.fluid == Fluids.EMPTY) {
            placePos = level.getBlockState(pos).getCollisionShape(level, pos).isEmpty() ? pos : relativePos;
        } else {
            BlockState state = level.getBlockState(pos);
            placePos = state.getBlock() instanceof LiquidBlockContainer container && container.canPlaceLiquid(player, level, pos, state, this.fluid) ? pos : relativePos;
            BucketItem vanillaBucket = (BucketItem) (this.fluid == Fluids.LAVA ? Items.LAVA_BUCKET : Items.WATER_BUCKET);

            if (!vanillaBucket.emptyContents(player, level, placePos, hitResult, stack)) {
                return InteractionResultHolder.fail(stack);
            }
        }

        if (level instanceof ServerLevel serverLevel) {
            this.spawn(serverLevel, stack, placePos);
            level.gameEvent(player, GameEvent.ENTITY_PLACE, placePos);
        }
        if (this.emptySound != null) {
            level.playSound(player, placePos, this.emptySound.get(), SoundSource.NEUTRAL, 1.0F, 1.0F);
        }
        player.awardStat(Stats.ITEM_USED.get(this));

        if (player.getAbilities().instabuild) {
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
        return InteractionResultHolder.sidedSuccess(this.getRemainder(stack), level.isClientSide());
    }

    public ItemStack getRemainder(ItemStack stack) {
        int fluidLeft = this.getFullness(stack) - 1;
        Item fluidBucket = this.getFilledBucket(this.fluid);

        if (this.fluid == Fluids.EMPTY || fluidLeft <= 0 || fluidBucket == null) {
            return this.emptyCopy(stack);
        }
        ItemStack result = stack.transmuteCopy(fluidBucket, 1);
        result.remove(DataComponents.BUCKET_ENTITY_DATA);
        result.set(ModDataComponents.STORED_FLUID_AMOUNT, fluidLeft);
        return result;
    }

    private void spawn(ServerLevel level, ItemStack stack, BlockPos pos) {
        if (this.entityType.get().spawn(level, stack, null, pos, MobSpawnType.BUCKET, true, false) instanceof Bucketable bucketable) {
            bucketable.loadFromBucketTag(stack.getOrDefault(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY).copyTag());
            bucketable.setFromBucket(true);
        }
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        if (this.entityType.get() != EntityType.TROPICAL_FISH) {
            return;
        }
        CustomData data = stack.getOrDefault(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY);
        if (data.isEmpty()) {
            return;
        }
        data.read(TropicalFish.Variant.CODEC.fieldOf("BucketVariantTag")).result().ifPresent(variant -> {
            ChatFormatting[] style = new ChatFormatting[]{ChatFormatting.ITALIC, ChatFormatting.GRAY};
            int index = TropicalFish.COMMON_VARIANTS.indexOf(variant);

            if (index != -1) {
                tooltip.add(Component.translatable(TropicalFish.getPredefinedName(index)).withStyle(style));
                return;
            }
            String base = "color.minecraft." + variant.baseColor();
            String pattern = "color.minecraft." + variant.patternColor();
            tooltip.add(variant.pattern().displayName().plainCopy().withStyle(style));
            MutableComponent colors = Component.translatable(base);
            if (!base.equals(pattern)) {
                colors.append(", ").append(Component.translatable(pattern));
            }
            tooltip.add(colors.withStyle(style));
        });
    }
}
