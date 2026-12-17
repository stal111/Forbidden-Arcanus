package com.stal111.forbidden_arcanus.common.event;

import net.minecraft.world.InteractionResult;
import com.stal111.forbidden_arcanus.common.item.bucket.EdelwoodBucketInteractions;
import com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssenceType;
import com.stal111.forbidden_arcanus.common.entity.attribute.FAAttributes;
import com.stal111.forbidden_arcanus.common.essence.EssenceHelper;
import com.stal111.forbidden_arcanus.common.item.QuantumCatcherItem;
import com.stal111.forbidden_arcanus.common.item.modifier.SoulboundInventory;
import com.stal111.forbidden_arcanus.common.network.clientbound.UpdateEssencePayload;
import com.stal111.forbidden_arcanus.core.config.BlockConfig;
import com.stal111.forbidden_arcanus.core.init.ModBlocks;
import com.stal111.forbidden_arcanus.core.init.other.ModAttachmentTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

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
            EssenceHelper.getEssenceProvider(player).ifPresent(provider -> {
               provider.updateAmount(EssenceType.AUREAL, value -> value + (int) player.getAttributeValue(FAAttributes.AUREAL_REGENERATION));
            });
        }
    }

    @SubscribeEvent
    public void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();

        if (EdelwoodBucketInteractions.onEntityInteract(player, event.getHand(), event.getTarget())) {
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
            return;
        }

        if (event.getTarget() instanceof LivingEntity entity && stack.getItem() instanceof QuantumCatcherItem item) {
            event.setCancellationResult(item.onEntityInteract(stack, player, entity));
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onPlayerJoinLevel(EntityJoinLevelEvent event) {
        Entity entity = event.getEntity();

        if (entity instanceof ServerPlayer player) {
            EssenceHelper.getEssenceProvider(player).ifPresent(provider -> {
                PacketDistributor.sendToPlayer(player, new UpdateEssencePayload(provider.asStorage(EssenceType.AUREAL)));
            });
        }
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            SoulboundInventory inventory = player.getData(ModAttachmentTypes.SOULBOUND_INVENTORY);

            for (SoulboundInventory.Entry entry : inventory.entries()) {
                player.getInventory().setItem(entry.slot(), entry.stack());
            }
        }
    }

    @SubscribeEvent
    public void onRightClickCauldron(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock event) {
        net.minecraft.world.level.Level level = event.getLevel();
        net.minecraft.core.BlockPos pos = event.getPos();
        if (!level.getBlockState(pos).is(net.minecraft.world.level.block.Blocks.CAULDRON)) {
            return;
        }
        net.minecraft.world.item.ItemStack stack = event.getItemStack();
        for (com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssenceType type : com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssenceType.values()) {
            if (com.stal111.forbidden_arcanus.common.block.entity.EssenceCauldronBlockEntity.essenceIn(stack, type) > 0) {
                if (!level.isClientSide()) {
                    level.setBlockAndUpdate(pos, com.stal111.forbidden_arcanus.core.init.ModBlocks.ESSENCE_CAULDRON.get().defaultBlockState().setValue(com.stal111.forbidden_arcanus.common.block.properties.ModBlockStateProperties.ESSENCE_TYPE, type));
                    if (level.getBlockEntity(pos) instanceof com.stal111.forbidden_arcanus.common.block.entity.EssenceCauldronBlockEntity blockEntity) {
                        blockEntity.tryFill(stack, event.getEntity(), event.getHand());
                    }
                }
                event.setCanceled(true);
                event.setCancellationResult(net.minecraft.world.InteractionResult.sidedSuccess(level.isClientSide()));
                return;
            }
        }
    }
}
