package com.stal111.forbidden_arcanus.common.block.entity;

import com.stal111.forbidden_arcanus.core.init.ModBlockEntities;
import com.stal111.forbidden_arcanus.core.init.ModItems;
import com.stal111.forbidden_arcanus.util.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;

/**
 * Black Hole Block Entity <br>
 * Forbidden Arcanus - com.stal111.forbidden_arcanus.common.block.entity.BlackHoleBlockEntity
 *
 * @author stal111
 * @version 1.19 - 2.1.0
 */
public class BlackHoleBlockEntity extends BlockEntity {

    private static final double DAMAGE_DISTANCE = 0.6D;
    private static final int PLAYER_SEARCH_DISTANCE = 6;

    private static final String THROWN_OUT_TAG = "forbidden_arcanus:thrown_out_of_black_hole";

    private final List<ItemEntity> thrownOutItems = new ArrayList<>();

    private double stored_xp;
    public int rotation = 0;
    public int tickCounter;
    public int auraTexture = 0;

    public BlackHoleBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BLACK_HOLE.get(), pos, state);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, BlackHoleBlockEntity blockEntity) {
        blockEntity.rotation++;
        blockEntity.tickCounter++;

        if (blockEntity.tickCounter == 5 || blockEntity.tickCounter == 10) {
            blockEntity.auraTexture++;
        } else if (blockEntity.tickCounter == 15) {
            blockEntity.tickCounter = 0;
            blockEntity.auraTexture = 0;
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BlackHoleBlockEntity blockEntity) {
        List<Entity> entities = level.getEntities(null, new AABB(pos.getX() + 0.5 - 5, pos.getY() + 0.5 - 5, pos.getZ() + 0.5 - 5, pos.getX() + 0.5 + 5, pos.getY() + 0.5 + 5, pos.getZ() + 0.5 + 5));

        for (Entity entity : entities) {
            if (!entity.getType().is(ModTags.EntityTypes.BLACK_HOLE_AFFECTED)) {
                continue;
            }

            if (entity instanceof ItemEntity itemEntity && !blockEntity.isAffectedItem(itemEntity)) {
                continue;
            }

            if (entity instanceof ItemEntity itemEntity && itemEntity.getItem().is(ModItems.MUNDABITUR_DUST.get()) && entity.position().distanceTo(pos.getCenter()) <= DAMAGE_DISTANCE * 2) {
                itemEntity.getItem().shrink(1);
                if (itemEntity.getItem().isEmpty()) {
                    itemEntity.discard();
                }
                level.playSound(null, pos, net.minecraft.sounds.SoundEvents.ENDERMAN_TELEPORT, net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 0.6F);
                ((net.minecraft.server.level.ServerLevel) level).sendParticles(net.minecraft.core.particles.ParticleTypes.REVERSE_PORTAL, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 40, 0.3, 0.3, 0.3, 0.2);
                level.removeBlock(pos, false);
                return;
            }

            double distance = entity.position().distanceTo(pos.getCenter());
            double movementFactor = blockEntity.getMovementFactor(distance);

            if (entity instanceof net.minecraft.world.entity.LivingEntity livingEntity && level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                movementFactor *= 1.0F - com.stal111.forbidden_arcanus.common.item.enchantment.ModEnchantmentHelper.getPullResistance(serverLevel, livingEntity.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.FEET));
            }

            entity.push((pos.getX() + 0.5 - entity.getX()) * movementFactor, (pos.getY() + 0.5 - entity.getY() + 1.25) * movementFactor, (pos.getZ() + 0.5 - entity.getZ()) * movementFactor);

            if (distance <= DAMAGE_DISTANCE) {
                if (entity instanceof ExperienceOrb experienceOrb) {
                    blockEntity.stored_xp += experienceOrb.getValue();

                    if (blockEntity.stored_xp >= 60) {
                        blockEntity.throwOutItemStack(level, new ItemStack(ModItems.CONDENSED_EXPERIENCE.get()), pos.getCenter());
                        blockEntity.stored_xp = 0;
                    }
                    experienceOrb.kill();
                } else {
                    entity.hurt(level.damageSources().magic(), 4);
                }
            }
        }

        blockEntity.thrownOutItems.removeIf(itemEntity -> !itemEntity.isAlive());
    }

    public boolean isAffectedItem(ItemEntity entity) {
        return !this.thrownOutItems.contains(entity) && !entity.getPersistentData().getBoolean(THROWN_OUT_TAG) && !entity.getItem().is(ModTags.Items.BLACK_HOLE_UNAFFECTED);
    }

    private void throwOutItemStack(Level level, ItemStack stack, Vec3 pos) {
        ItemEntity item = new ItemEntity(level, pos.x(), pos.y(), pos.z(), stack);
        Player nearestPlayer = level.getNearestPlayer(pos.x(), pos.y(), pos.z(), PLAYER_SEARCH_DISTANCE, false);

        if (nearestPlayer == null) {
            this.setRandomVelocity(item, level.getRandom());
        } else {
            item.push((nearestPlayer.getX() - item.getX()) * 0.09, (nearestPlayer.getY() - item.getY() + 1.25) * 0.09, (nearestPlayer.getZ() - item.getZ()) * 0.09);
        }

        item.getPersistentData().putBoolean(THROWN_OUT_TAG, true);
        this.thrownOutItems.add(item);

        level.addFreshEntity(item);
    }

    private double getMovementFactor(double distance) {
        return distance <= 3 ? 0.035 : 0.02;
    }

    private void setRandomVelocity(ItemEntity itemEntity, RandomSource random) {
        double x = random.nextDouble();
        double y = random.nextDouble();
        double z = random.nextDouble();

        itemEntity.setDeltaMovement(random.nextBoolean() ? x : -x, random.nextBoolean() ? y : -y, random.nextBoolean() ? z : -z);
    }

    @Override
    protected void loadAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider lookupProvider) {
        super.loadAdditional(tag, lookupProvider);
        this.stored_xp = tag.getDouble("StoredXP");
    }

    @Override
    public void saveAdditional(@Nonnull CompoundTag tag, HolderLookup.@NotNull Provider lookupProvider) {
        super.saveAdditional(tag, lookupProvider);
        tag.putDouble("StoredXP", this.stored_xp);
    }
}
