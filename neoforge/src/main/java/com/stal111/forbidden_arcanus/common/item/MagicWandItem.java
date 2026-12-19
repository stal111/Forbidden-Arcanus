package com.stal111.forbidden_arcanus.common.item;

import com.stal111.forbidden_arcanus.common.item.component.AurealCost;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.EquipmentSlotGroup;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import com.stal111.forbidden_arcanus.common.entity.projectile.AurealMissile;
import com.stal111.forbidden_arcanus.common.essence.EssenceHelper;
import com.stal111.forbidden_arcanus.core.init.ModDataComponents;
import com.stal111.forbidden_arcanus.core.init.ModSounds;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;
import com.stal111.forbidden_arcanus.common.item.wand.WandMaterial;
import com.stal111.forbidden_arcanus.common.item.wand.WandMaterialStats;
import com.stal111.forbidden_arcanus.core.registry.FARegistries;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import org.jetbrains.annotations.Nullable;

public class MagicWandItem extends Item {

    private static final float CHARGE_DURATION = 30.0F;

    public static final float ATTACK_DAMAGE = 2.0F;
    public static final float ATTACK_SPEED = -2.4F;
    private static final float MISSILE_DAMAGE = 5.0F;
    private static final float DAMAGE_SCALE = 0.5F;
    private static final float MISSILE_SPEED = 1.1F;
    private static final float MISSILE_INACCURACY = 0.5F;

    public MagicWandItem(Properties properties) {
        super(properties.attributes(ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, ATTACK_DAMAGE, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, ATTACK_SPEED, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build()));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> components, TooltipFlag flag) {
        stack.addToTooltip(ModDataComponents.WAND_PARTS, context, components::add, flag);
        var pommel = stack.get(ModDataComponents.POMMEL_MATERIAL);
        var transition = stack.get(ModDataComponents.TRANSITION_MATERIAL);
        if (pommel != null) {
            components.add(Component.translatable("tooltip.forbidden_arcanus.wand.pommel", Component.translatable("wand_material.forbidden_arcanus." + pommel.location().getPath())).withStyle(ChatFormatting.GRAY));
        }
        if (transition != null) {
            components.add(Component.translatable("tooltip.forbidden_arcanus.wand.transition", Component.translatable("wand_material.forbidden_arcanus." + transition.location().getPath())).withStyle(ChatFormatting.GRAY));
        }
        components.add(Component.translatable("tooltip.forbidden_arcanus.spell_damage", String.format(Locale.ROOT, "%.1f", MISSILE_DAMAGE + materialStats(stack, context.registries()).damage() * DAMAGE_SCALE)).withStyle(ChatFormatting.DARK_GREEN));
        components.add(Component.translatable("tooltip.forbidden_arcanus.charge_time", String.format(Locale.ROOT, "%.1f", CHARGE_DURATION / 20.0F)).withStyle(ChatFormatting.DARK_GREEN));
        components.add(Component.translatable("tooltip.forbidden_arcanus.aureal_cost", stack.getOrDefault(ModDataComponents.AUREAL_COST, AurealCost.ZERO).value()).withStyle(ChatFormatting.DARK_GREEN));
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);

        if (EssenceHelper.hasEnoughAureal(level, player, stack)) {
            player.startUsingItem(usedHand);

            return InteractionResultHolder.consume(player.getItemInHand(usedHand));
        }

        return super.use(level, player, usedHand);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity livingEntity, int timeLeft) {
        if (!level.isClientSide() && (stack.getUseDuration(livingEntity) - timeLeft) >= CHARGE_DURATION) {
            if (EssenceHelper.hasEnoughAureal(level, livingEntity, stack)) {
                this.shootProjectile(level, livingEntity, materialStats(stack, level.registryAccess()));

                EssenceHelper.consumeAureal(livingEntity, stack);
            }
        }
    }

    public static WandMaterialStats materialStats(ItemStack stack, @Nullable HolderLookup.Provider registries) {
        WandMaterialStats stats = WandMaterialStats.NONE;
        if (registries == null) {
            return stats;
        }
        for (ResourceKey<WandMaterial> key : new ResourceKey[]{stack.get(ModDataComponents.POMMEL_MATERIAL), stack.get(ModDataComponents.TRANSITION_MATERIAL)}) {
            if (key != null) {
                stats = registries.lookup(FARegistries.WAND_MATERIAL).flatMap(lookup -> lookup.get(key)).map(holder -> holder.value().stats()).map(stats::plus).orElse(stats);
            }
        }
        return stats;
    }

    private void shootProjectile(Level level, LivingEntity livingEntity, WandMaterialStats stats) {
        AurealMissile aurealMissile = new AurealMissile(livingEntity, level, livingEntity.position().x(), livingEntity.getEyePosition().y(), livingEntity.position().z());
        aurealMissile.setDamage(MISSILE_DAMAGE + stats.damage() * DAMAGE_SCALE);
        aurealMissile.shootFromRotation(livingEntity, livingEntity.getXRot(), livingEntity.getYRot(), 0.0F, Math.max(0.3F, MISSILE_SPEED + stats.projectileSpeed()), Math.max(0.0F, MISSILE_INACCURACY - stats.accuracy()));

        level.addFreshEntity(aurealMissile);

        level.playSound(null, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(), ModSounds.MAGIC_WAND_CAST.get(), livingEntity.getSoundSource(), 1.0F, 1.0F + (level.random.nextFloat() - level.random.nextFloat()) * 0.2F);
    }

    public static float getUseProgress(ItemStack stack, LivingEntity entity) {
        return entity.isUsingItem() ? Math.min(CHARGE_DURATION, stack.getUseDuration(entity) - entity.getUseItemRemainingTicks()) / CHARGE_DURATION : 0.0F;
    }
}
