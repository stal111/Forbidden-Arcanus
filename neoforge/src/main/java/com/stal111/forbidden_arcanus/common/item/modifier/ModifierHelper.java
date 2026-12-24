package com.stal111.forbidden_arcanus.common.item.modifier;

import com.stal111.forbidden_arcanus.common.item.modifier.effect.ModifierEffect;
import com.stal111.forbidden_arcanus.core.init.ModDataComponents;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentGetter;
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

    public static Optional<Holder<ItemModifier>> getModifierHolder(DataComponentGetter components) {
        return Optional.ofNullable(components.get(ModDataComponents.ITEM_MODIFIER.get()));
    }

    public static Optional<ItemModifier> getModifier(DataComponentGetter components) {
        return getModifierHolder(components).map(Holder::value);
    }

    public static void setModifier(ItemStack stack, Holder<ItemModifier> modifier) {
        stack.set(ModDataComponents.ITEM_MODIFIER, modifier);
    }

    public static void removeModifier(ItemStack stack) {
        stack.remove(ModDataComponents.ITEM_MODIFIER);
    }

    public static boolean hasModifier(DataComponentGetter components) {
        return components.get(ModDataComponents.ITEM_MODIFIER.get()) != null;
    }

    public static boolean hasModifier(DataComponentGetter components, ResourceKey<ItemModifier> key) {
        return getModifierHolder(components).map(holder -> holder.is(key)).orElse(false);
    }

    public static boolean hasModifier(DataComponentGetter components, Holder<ItemModifier> modifier) {
        return getModifierHolder(components).map(holder -> holder.equals(modifier)).orElse(false);
    }

    public static <T extends ModifierEffect> Stream<T> getEffects(DataComponentGetter components, Class<T> type) {
        return getModifier(components).map(modifier -> modifier.getEffects(type)).orElseGet(Stream::empty);
    }

    public static boolean hasEffect(DataComponentGetter components, Class<? extends ModifierEffect> type) {
        return getModifier(components).map(modifier -> modifier.hasEffect(type)).orElse(false);
    }
}
