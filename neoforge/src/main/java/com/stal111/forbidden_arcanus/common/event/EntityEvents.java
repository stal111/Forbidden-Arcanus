package com.stal111.forbidden_arcanus.common.event;

import com.stal111.forbidden_arcanus.common.entity.attribute.FAAttributes;
import com.stal111.forbidden_arcanus.common.essence.EssenceHelper;
import com.stal111.forbidden_arcanus.common.item.component.PreventsDamage;
import com.stal111.forbidden_arcanus.common.item.modifier.ModifierHelper;
import com.stal111.forbidden_arcanus.common.item.modifier.SoulboundInventory;
import com.stal111.forbidden_arcanus.common.item.modifier.effect.KeepOnDeathEffect;
import com.stal111.forbidden_arcanus.core.init.ModDataComponents;
import com.stal111.forbidden_arcanus.core.init.ModItems;
import com.stal111.forbidden_arcanus.core.init.other.ModAttachmentTypes;
import com.stal111.forbidden_arcanus.util.ModTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.event.entity.EntityInvulnerabilityCheckEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber
public class EntityEvents {

    @SubscribeEvent
    public static void onAttributeModification(EntityAttributeModificationEvent event) {
        event.add(EntityTypes.PLAYER, FAAttributes.AUREAL_REGENERATION);
    }

    @SubscribeEvent
    public static void onEntityDamage(LivingDamageEvent.Post event) {
        DamageSource source = event.getSource();

        if (source.is(DamageTypes.PLAYER_ATTACK) && source.getEntity() instanceof Player player && !event.getEntity().is(ModTags.EntityTypes.TEST_TUBE_BLACKLISTED)) {
            if (player.getOffhandItem().is(ModItems.TEST_TUBE)) {
                player.setItemInHand(InteractionHand.OFF_HAND, ModItems.BLOOD_TEST_TUBE.get().getDefaultInstance());
            }

            ItemStack stack = player.getOffhandItem();

            if (stack.is(ModTags.Items.RECEIVES_BLOOD)) {
                EssenceHelper.getEssenceStorage(stack).ifPresent(storage -> {
                    storage.addEssence(stack, (int) (20 * event.getHealthDamage()));
                });
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        if (player.level().getGameRules().get(GameRules.KEEP_INVENTORY)) {
            return;
        }

        List<SoulboundInventory.Entry> saved = new ArrayList<>();

        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);

            if (!stack.isEmpty() && ModifierHelper.hasEffect(stack, KeepOnDeathEffect.class)) {
                saved.add(new SoulboundInventory.Entry(i, stack.copy()));
                player.getInventory().setItem(i, ItemStack.EMPTY);
            }
        }

        if (!saved.isEmpty()) {
            player.setData(ModAttachmentTypes.SOULBOUND_INVENTORY, SoulboundInventory.of(saved));
        }
    }

    @SubscribeEvent
    public static void onEntityInvulnerabilityCheck(EntityInvulnerabilityCheckEvent event) {
        if (event.isInvulnerable() || !(event.getEntity() instanceof LivingEntity entity) || !(entity.level() instanceof ServerLevel level)) {
            return;
        }

        DamageSource source = event.getSource();

        for (EquipmentSlot slot : EquipmentSlot.VALUES) {
            ItemStack stack = entity.getItemBySlot(slot);

            if (stack.isEmpty() || stack.isBroken()) {
                continue;
            }

            PreventsDamage preventsDamage = stack.get(ModDataComponents.PREVENTS_DAMAGE);

            if (preventsDamage != null && preventsDamage.preventsDamage(level, slot, source, entity)) {
                event.setInvulnerable(true);
                return;
            }
        }
    }
}
