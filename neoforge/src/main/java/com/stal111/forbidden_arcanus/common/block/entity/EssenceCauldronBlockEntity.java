package com.stal111.forbidden_arcanus.common.block.entity;

import com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssenceType;
import com.stal111.forbidden_arcanus.common.block.properties.ModBlockStateProperties;
import com.stal111.forbidden_arcanus.common.essence.EssenceHelper;
import com.stal111.forbidden_arcanus.common.essence.EssenceValue;
import com.stal111.forbidden_arcanus.common.item.crafting.EssenceTransformRecipe;
import com.stal111.forbidden_arcanus.common.item.crafting.input.EssenceTransformInput;
import com.stal111.forbidden_arcanus.core.init.ModBlockEntities;
import com.stal111.forbidden_arcanus.core.init.ModRecipeTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class EssenceCauldronBlockEntity extends BlockEntity {

    public static final int CAPACITY = 3000;

    private final RecipeManager.CachedCheck<EssenceTransformInput, EssenceTransformRecipe> quickCheck = RecipeManager.createCheck(ModRecipeTypes.ESSENCE_TRANSFORM.get());
    private int amount;

    public EssenceCauldronBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ESSENCE_CAULDRON.get(), pos, state);
    }

    public EssenceType getEssenceType() {
        return this.getBlockState().getValue(ModBlockStateProperties.ESSENCE_TYPE);
    }

    public int getAmount() {
        return this.amount;
    }

    public float getFillPercentage() {
        return (float) this.amount / CAPACITY;
    }

    public static int essenceIn(ItemStack stack, EssenceType type) {
        var value = EssenceHelper.getEssenceValue(stack).filter(v -> v.type() == type).map(EssenceValue::amount).orElse(0);
        if (value > 0) {
            return value;
        }
        return EssenceHelper.getEssenceStorage(stack).filter(storage -> storage.value().type() == type).map(storage -> storage.amount()).orElse(0);
    }

    public static ItemStack extract(ItemStack stack, EssenceType type, int amount) {
        var storage = EssenceHelper.getEssenceStorage(stack).filter(s -> s.value().type() == type);
        if (storage.isPresent()) {
            ItemStack copy = stack.copy();
            storage.get().addEssence(copy, -amount);
            return copy;
        }
        ItemStack remainder = stack.getCraftingRemainingItem();
        ItemStack copy = stack.copy();
        copy.shrink(1);
        return copy.isEmpty() ? remainder : copy;
    }

    public ItemInteractionResult tryFill(ItemStack stack, Player player, InteractionHand hand) {
        EssenceType type = this.getEssenceType();
        int available = essenceIn(stack, type);
        int room = CAPACITY - this.amount;
        if (available <= 0 || room <= 0) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        boolean isStorage = EssenceHelper.getEssenceStorage(stack).isPresent() && EssenceHelper.getEssenceValue(stack).isEmpty();
        if (!isStorage && available > room) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        int moved = isStorage ? Math.min(available, room) : available;
        if (this.level != null && !this.level.isClientSide()) {
            ItemStack rest = player.hasInfiniteMaterials() ? stack : extract(stack, type, moved);
            player.setItemInHand(hand, rest);
            this.setAmount(this.amount + moved);
            this.level.playSound(null, this.worldPosition, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return ItemInteractionResult.sidedSuccess(this.level != null && this.level.isClientSide());
    }

    public void setAmount(int amount) {
        this.amount = Math.clamp(amount, 0, CAPACITY);
        if (this.level == null || this.level.isClientSide()) {
            return;
        }
        if (this.amount <= 0) {
            this.level.setBlockAndUpdate(this.worldPosition, Blocks.CAULDRON.defaultBlockState());
            return;
        }
        this.setChanged();
        this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL);
    }

    public void tryTransformItem(ServerLevel level, ItemStack stack) {
        if (stack.isEmpty() || this.amount <= 0) {
            return;
        }
        EssenceTransformInput input = new EssenceTransformInput(stack, EssenceValue.of(this.getEssenceType(), this.amount));
        this.quickCheck.getRecipeFor(input, level).map(RecipeHolder::value).ifPresent(recipe -> {
            ItemStack result = recipe.assemble(input, level.registryAccess());
            stack.shrink(1);
            EssenceType type = this.getEssenceType();
            this.setAmount(this.amount - recipe.essence().amount());
            DefaultDispenseItemBehavior.spawnItem(level, result, 2, Direction.UP, Vec3.atBottomCenterOf(this.worldPosition).relative(Direction.UP, 1.25));
            this.playEffects(level, type);
        });
    }

    private void playEffects(ServerLevel level, EssenceType type) {
        double x = this.worldPosition.getX() + 0.5D;
        double z = this.worldPosition.getZ() + 0.5D;
        double y = this.worldPosition.getY() + 0.3D + 0.6D * this.getFillPercentage();
        level.sendParticles(ParticleTypes.ENCHANT, x, y + 0.05D, z, 20, 0.16D, 0.08D, 0.16D, 0.15D);
        level.sendParticles(ParticleTypes.POOF, x, y + 0.08D, z, 4, 0.12D, 0.04D, 0.12D, 0.02D);
        level.playSound(null, this.worldPosition, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.8F, 1.2F);
        level.playSound(null, this.worldPosition, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.7F, 1.2F + level.getRandom().nextFloat() * 0.2F);
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("amount", this.amount);
    }

    @Override
    protected void loadAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.loadAdditional(tag, registries);
        this.amount = tag.getInt("amount");
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.@NotNull Provider registries) {
        return this.saveWithoutMetadata(registries);
    }
}
