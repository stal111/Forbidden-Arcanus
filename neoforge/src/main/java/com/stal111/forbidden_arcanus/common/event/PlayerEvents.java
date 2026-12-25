package com.stal111.forbidden_arcanus.common.event;

import com.stal111.forbidden_arcanus.common.block.entity.EssenceStorageBlockEntity;
import com.stal111.forbidden_arcanus.common.block.properties.ModBlockStateProperties;
import com.stal111.forbidden_arcanus.common.entity.attribute.FAAttributes;
import com.stal111.forbidden_arcanus.common.essence.EssenceHelper;
import com.stal111.forbidden_arcanus.common.essence.EssenceType;
import com.stal111.forbidden_arcanus.common.essence.source.EssenceSource;
import com.stal111.forbidden_arcanus.common.item.component.EntityCatcher;
import com.stal111.forbidden_arcanus.common.item.modifier.AreaMiningBlockBreaker;
import com.stal111.forbidden_arcanus.common.item.modifier.ItemModifier;
import com.stal111.forbidden_arcanus.common.item.modifier.ModifierHelper;
import com.stal111.forbidden_arcanus.common.item.modifier.SoulboundInventory;
import com.stal111.forbidden_arcanus.common.item.modifier.effect.FluidMiningSpeedEffect;
import com.stal111.forbidden_arcanus.common.item.modifier.effect.ItemMagnetEffect;
import com.stal111.forbidden_arcanus.common.item.modifier.effect.ModifierEffect;
import com.stal111.forbidden_arcanus.common.item.modifier.effect.PeriodicHealEffect;
import com.stal111.forbidden_arcanus.core.config.BlockConfig;
import com.stal111.forbidden_arcanus.core.init.ModBlocks;
import com.stal111.forbidden_arcanus.core.init.ModDataComponents;
import com.stal111.forbidden_arcanus.core.init.other.ModAttachmentTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Optional;

/**
 * Player Events <br>
 * Forbidden Arcanus - com.stal111.forbidden_arcanus.common.event.PlayerEvents
 *
 * @author stal111
 * @since 2021-11-28
 */
public class PlayerEvents {

    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Pre event) {
        Player player = event.getEntity();

        if (player.onClimbable() && !player.isCrouching() && player.getInBlockState().is(ModBlocks.EDELWOOD_LADDER.get())) {
            double multiplier = BlockConfig.EDELWOOD_LADDER_SPEED.get();

            if (!player.horizontalCollision) {
                multiplier *= 0.3F;
            }

            player.move(MoverType.SELF, new Vec3(0.0D, player.getDeltaMovement().y * multiplier, 0.0D));
        }

        if (!player.level().isClientSide() && player.level().getGameTime() % 100 == 0) {
            EssenceHelper.addEssence(player, EssenceType.AUREAL, (int) player.getAttributeValue(FAAttributes.AUREAL_REGENERATION));
        }
    }

    @SubscribeEvent
    public void onPlayerTickPost(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        Level level = player.level();

        if (level.isClientSide() || !player.isAlive()) {
            return;
        }

        Entity vehicle = player.getVehicle();
        boolean canPickupItems = !player.isSpectator() && (vehicle == null || vehicle.isRemoved());
        boolean canHeal = player.getHealth() < player.getMaxHealth();

        for (EquipmentSlot slot : EquipmentSlot.VALUES) {
            ItemStack stack = player.getItemBySlot(slot);

            if (stack.isEmpty() || stack.isBroken()) {
                continue;
            }

            ItemModifier modifier = ModifierHelper.getModifier(stack).orElse(null);

            if (modifier == null) {
                continue;
            }

            for (ModifierEffect effect : modifier.effects()) {
                if (canPickupItems && effect instanceof ItemMagnetEffect(
                        EquipmentSlotGroup slots,
                        double horizontalRange,
                        double verticalRange,
                        boolean disableWhenSneaking
                )) {
                    if (slots.test(slot) && (!disableWhenSneaking || !player.isShiftKeyDown())) {
                        AABB aabb = player.getBoundingBox().inflate(horizontalRange, verticalRange, horizontalRange);

                        for (ItemEntity itemEntity : level.getEntitiesOfClass(ItemEntity.class, aabb)) {
                            if (!itemEntity.isRemoved()) {
                                itemEntity.playerTouch(player);
                            }
                        }
                    }
                } else if (canHeal && effect instanceof PeriodicHealEffect(
                        EquipmentSlotGroup slots,
                        float amount,
                        int intervalTicks,
                        Optional<TagKey<Fluid>> requiredEyeFluid
                )) {
                    if (slots.test(slot) && player.tickCount % intervalTicks == 0 && (requiredEyeFluid.isEmpty() || player.isEyeInFluid(requiredEyeFluid.get()))) {
                        player.heal(amount);
                        canHeal = player.getHealth() < player.getMaxHealth();
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();

        boolean compensatedSubmerged = false;
        boolean compensatedAirborne = false;
        float speed = event.getNewSpeed();
        float multiplier = 1.0F;

        for (EquipmentSlot slot : EquipmentSlot.VALUES) {
            ItemStack stack = player.getItemBySlot(slot);

            if (stack.isEmpty() || stack.isBroken()) {
                continue;
            }

            ItemModifier modifier = ModifierHelper.getModifier(stack).orElse(null);
            if (modifier == null) {
                continue;
            }

            for (ModifierEffect modifierEffect : modifier.effects()) {
                if (!(modifierEffect instanceof FluidMiningSpeedEffect(
                        EquipmentSlotGroup slots,
                        TagKey<Fluid> fluid1,
                        boolean ignoreSubmergedPenalty,
                        boolean ignoreAirbornePenalty,
                        float speedMultiplier
                ))) {
                    continue;
                }

                if (!slots.test(slot) || !player.isEyeInFluid(fluid1)) {
                    continue;
                }

                if (ignoreSubmergedPenalty && !compensatedSubmerged && player.isEyeInFluidMatching(player, (p, fluid, _) -> fluid.value().isReducedMiningSpeed(p))) {
                    double submergedSpeed = player.getAttributeValue(Attributes.SUBMERGED_MINING_SPEED);

                    if (submergedSpeed > 0.0D && submergedSpeed < 1.0D) {
                        speed /= (float) submergedSpeed;
                        compensatedSubmerged = true;
                    }
                }

                if (ignoreAirbornePenalty && !compensatedAirborne && !player.onGround()) {
                    speed *= 5.0F;
                    compensatedAirborne = true;
                }

                multiplier *= speedMultiplier;
            }
        }

        if (compensatedSubmerged || compensatedAirborne || multiplier != 1.0F) {
            event.setNewSpeed(speed * multiplier);
        }
    }

    @SubscribeEvent
    public void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();

        EntityCatcher entityCatcher = stack.get(ModDataComponents.ENTITY_CATCHER);

        if (event.getTarget() instanceof LivingEntity entity && entityCatcher != null) {
            event.setCancellationResult(entityCatcher.onEntityInteract(stack, player, entity));
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        ServerPlayer player = event.getEntity();

        if (!player.hasData(ModAttachmentTypes.SOULBOUND_INVENTORY)) {
            return;
        }

        SoulboundInventory inventory = player.getData(ModAttachmentTypes.SOULBOUND_INVENTORY);
        player.removeData(ModAttachmentTypes.SOULBOUND_INVENTORY);

        for (SoulboundInventory.Entry entry : inventory.entries()) {
            ItemStack copy = entry.stack().copy();
            int slot = entry.slot();

            if (slot >= 0 && slot < player.getInventory().getContainerSize() && player.getInventory().getItem(slot).isEmpty()) {
                player.getInventory().setItem(slot, copy);
            } else {
                player.getInventory().placeItemBackInInventory(copy, Prediction.SERVER_ONLY);
            }
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        AreaMiningBlockBreaker.stop(event.getEntity().level(), event.getEntity());
    }

    @SubscribeEvent
    public void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        AreaMiningBlockBreaker.stop(event.getEntity().level(), event.getEntity());
    }

    @SubscribeEvent
    public void onServerStopping(ServerStoppingEvent event) {
        AreaMiningBlockBreaker.clearServer();
    }

    @SubscribeEvent
    public void onUseItemOnBlock(UseItemOnBlockEvent event) {
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);

        if (state.is(Blocks.CAULDRON)) {
            EssenceSource.findValidSource(event.getItemStack()).ifPresent(match -> {
                if (!level.isClientSide()) {
                    level.setBlockAndUpdate(pos, ModBlocks.ESSENCE_CAULDRON.get().defaultBlockState().setValue(ModBlockStateProperties.ESSENCE_TYPE, match.type()));

                    if (level.getBlockEntity(pos) instanceof EssenceStorageBlockEntity blockEntity) {
                        blockEntity.tryFillWithEssence(match.source(), event.getItemStack(), event.getPlayer(), event.getHand());
                    }
                }

                event.cancelWithResult(InteractionResult.SUCCESS);
            });
        }

        if (!event.isCanceled() && event.getUsePhase() == UseItemOnBlockEvent.UsePhase.ITEM_AFTER_BLOCK) {
            EntityCatcher entityCatcher = event.getItemStack().get(ModDataComponents.ENTITY_CATCHER);

            if (entityCatcher != null) {
                InteractionResult result = entityCatcher.releaseEntity(event.getUseOnContext());

                if (result != InteractionResult.PASS) {
                    event.cancelWithResult(result);
                }
            }
        }
    }
}
