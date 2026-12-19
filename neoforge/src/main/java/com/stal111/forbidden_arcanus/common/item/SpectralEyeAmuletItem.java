package com.stal111.forbidden_arcanus.common.item;

import com.stal111.forbidden_arcanus.common.integration.curios.CuriosCompat;
import net.neoforged.fml.ModList;
import com.stal111.forbidden_arcanus.common.item.component.ToggleableState;
import com.stal111.forbidden_arcanus.core.init.ModDataComponents;
import com.stal111.forbidden_arcanus.core.init.ModMobEffects;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class SpectralEyeAmuletItem extends Item {

	public SpectralEyeAmuletItem(Item.Properties properties) {
		super(properties);
	}
	
	@Override
	public void inventoryTick(ItemStack stack, Level level, Entity entity, int itemSlot, boolean isSelected) {
		if (entity instanceof LivingEntity livingEntity) {
			applyVision(stack, livingEntity);
		}
		super.inventoryTick(stack, level, entity, itemSlot, isSelected);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);

		toggle(stack, player);

		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
		stack.addToTooltip(ModDataComponents.TOGGLEABLE_STATE, context, tooltipComponents::add, tooltipFlag);
	}

	public static void applyVision(ItemStack stack, LivingEntity entity) {
		if (isActive(stack) && !entity.level().isClientSide()) {
			entity.addEffect(new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModMobEffects.SPECTRAL_VISION.get()), 20, 0, false, false, true));
		}
	}

	public static boolean toggle(ItemStack stack, LivingEntity holder) {
		stack.update(ModDataComponents.TOGGLEABLE_STATE, ToggleableState.DEFAULT, ToggleableState::toggle);
		boolean active = isActive(stack);
		if (!active && !holder.level().isClientSide()) {
			holder.removeEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModMobEffects.SPECTRAL_VISION.get()));
		}
		return active;
	}

	public static ItemStack findAmulet(Player player) {
		if (ModList.get().isLoaded("curios")) {
			ItemStack worn = CuriosCompat.wornAmulet(player);
			if (!worn.isEmpty()) {
				return worn;
			}
		}
		for (ItemStack stack : player.getInventory().items) {
			if (stack.getItem() instanceof SpectralEyeAmuletItem) {
				return stack;
			}
		}
		ItemStack offhand = player.getOffhandItem();
		return offhand.getItem() instanceof SpectralEyeAmuletItem ? offhand : ItemStack.EMPTY;
	}

	public static boolean isActive(ItemStack stack) {
		return stack.getOrDefault(ModDataComponents.TOGGLEABLE_STATE, ToggleableState.DEFAULT).active();
	}
}