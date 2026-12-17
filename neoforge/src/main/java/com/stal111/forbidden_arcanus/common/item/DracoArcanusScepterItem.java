package com.stal111.forbidden_arcanus.common.item;

import com.stal111.forbidden_arcanus.common.entity.projectile.EnergyBall;
import com.stal111.forbidden_arcanus.core.init.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;

import javax.annotation.Nonnull;
import java.util.List;
import java.util.Locale;

/**
 * Draco Arcanus Scepter Item <br>
 * Forbidden Arcanus - com.stal111.forbidden_arcanus.common.item.DracoArcanusScepterItem
 *
 * @author stal111
 * @version 2.0.0
 */
public class DracoArcanusScepterItem extends Item {

	private static final int USE_DURATION = 30;
	private static final int COOLDOWN_TICKS = 10;

	public static final float ATTACK_DAMAGE = 6.0F;
	public static final float ATTACK_SPEED = -2.6F;

	public DracoArcanusScepterItem(Item.Properties properties) {
		super(properties.attributes(createAttributes()));
	}

	public static ItemAttributeModifiers createAttributes() {
		return ItemAttributeModifiers.builder()
				.add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, ATTACK_DAMAGE, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
				.add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, ATTACK_SPEED, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
				.build();
	}

	@Override
	public void appendHoverText(@Nonnull ItemStack stack, @Nonnull TooltipContext context, @Nonnull List<Component> tooltip, @Nonnull TooltipFlag flag) {
		tooltip.add(Component.translatable("tooltip.forbidden_arcanus.charge_time", String.format(Locale.ROOT, "%.1f", USE_DURATION / 20.0F)).withStyle(ChatFormatting.DARK_GREEN));
		tooltip.add(Component.translatable("tooltip.forbidden_arcanus.cooldown", String.format(Locale.ROOT, "%.1f", COOLDOWN_TICKS / 20.0F)).withStyle(ChatFormatting.DARK_GREEN));
	}

	@Nonnull
	@Override
	public ItemStack finishUsingItem(@Nonnull ItemStack stack, @Nonnull Level level, @Nonnull LivingEntity livingEntity) {
		if (livingEntity instanceof Player player) {
			if (!level.isClientSide()) {
				level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.ENERGY_BALL_LAUNCH.get(), SoundSource.NEUTRAL, 1.0f, 1.0f);

				EnergyBall energyBall = new EnergyBall(level, player, player.getLookAngle().x * 1, player.getLookAngle().y * 1, player.getLookAngle().z * 1);
				energyBall.setPos(energyBall.getX(), player.getY() + player.getEyeHeight(), energyBall.getZ());

				level.addFreshEntity(energyBall);
			}
			player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
		}
		return super.finishUsingItem(stack, level, livingEntity);
	}

	@Nonnull
	@Override
	public InteractionResultHolder<ItemStack> use(@Nonnull Level level, @Nonnull Player player, @Nonnull InteractionHand hand) {
		player.startUsingItem(hand);

		return new InteractionResultHolder<>(InteractionResult.sidedSuccess(level.isClientSide()), player.getItemInHand(hand));
	}

	@Nonnull
	@Override
	public UseAnim getUseAnimation(@Nonnull ItemStack stack) {
		return UseAnim.BOW;
	}
	
	@Override
	public int getUseDuration(@Nonnull ItemStack stack, LivingEntity entity) {
		return USE_DURATION;
	}

	@Override
	public boolean isEnchantable(@Nonnull ItemStack stack) {
		return false;
	}

	public static float getUseProgress(ItemStack stack, LivingEntity entity) {
		return entity.isUsingItem() && entity.getUseItem() == stack ? Math.min(USE_DURATION, stack.getUseDuration(entity) - entity.getUseItemRemainingTicks()) / (float) USE_DURATION : 0.0F;
	}
}
