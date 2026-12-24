package com.stal111.forbidden_arcanus.common.item.modifier;

import com.stal111.forbidden_arcanus.common.item.modifier.effect.ModifierEffect;
import com.stal111.forbidden_arcanus.core.init.ModDataComponents;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;
import java.util.stream.Stream;

/**
 * Helper class for managing item modifiers.
 *
 * @author stal111
 * @since 2021-11-24
 */
public class ModifierHelper {

    public static Optional<Holder<ItemModifier>> getModifierHolder(ItemStack stack) {
        return Optional.ofNullable(stack.get(ModDataComponents.ITEM_MODIFIER));
    }

    public static Optional<ItemModifier> getModifier(ItemStack stack) {
        return getModifierHolder(stack).map(Holder::value);
    }

    public static void setModifier(ItemStack stack, Holder<ItemModifier> modifier) {
        stack.set(ModDataComponents.ITEM_MODIFIER, modifier);

        modifier.value().onApplied(stack);
    }

    public static void removeModifier(ItemStack stack) {
        stack.remove(ModDataComponents.ITEM_MODIFIER);
    }

    public static boolean hasModifier(ItemStack stack) {
        return stack.has(ModDataComponents.ITEM_MODIFIER);
    }

    public static boolean hasModifier(ItemStack stack, ResourceKey<ItemModifier> key) {
        return getModifierHolder(stack).map(holder -> holder.is(key)).orElse(false);
    }

    public static boolean hasModifier(ItemStack stack, Holder<ItemModifier> modifier) {
        return getModifierHolder(stack).map(holder -> holder.equals(modifier)).orElse(false);
    }

    public static <T extends ModifierEffect> Stream<T> getEffects(ItemStack stack, Class<T> type) {
        return getModifier(stack).map(modifier -> modifier.getEffects(type)).orElseGet(Stream::empty);
    }

    public static boolean hasEffect(ItemStack stack, Class<? extends ModifierEffect> type) {
        return getModifier(stack).map(modifier -> modifier.hasEffect(type)).orElse(false);
    }
}
