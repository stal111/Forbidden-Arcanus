package com.stal111.forbidden_arcanus.common.item.modifier;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.common.item.modifier.effect.ModifierEffect;
import com.stal111.forbidden_arcanus.core.init.ModDataComponents;
import com.stal111.forbidden_arcanus.core.registry.FARegistries;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * Item Modifier <br>
 * Forbidden Arcanus - com.stal111.forbidden_arcanus.common.item.modifier.ItemModifier
 *
 * @author stal111
 * @since 2021-11-24
 */
public record ItemModifier(
        ItemPredicate predicate,
        HolderSet<Item> incompatibleItems,
        HolderSet<Enchantment> incompatibleEnchantments,
        HolderSet<DataComponentType<?>> componentsToRemove,
        List<ModifierEffect> effects,
        DisplaySettings displaySettings) implements TooltipProvider {

    private static final String ITEM_NAME_FORMAT = Util.makeDescriptionId("modifier", ForbiddenArcanus.identifier("item_name_format"));
    private static final String TOOLTIP_KEY = Util.makeDescriptionId("tooltip", ForbiddenArcanus.identifier("modifier"));

    public static final Codec<ItemModifier> DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ItemPredicate.CODEC.fieldOf("predicate").forGetter(ItemModifier::predicate),
            RegistryCodecs.holderSet(Registries.ITEM).optionalFieldOf("incompatible_items", HolderSet.empty()).forGetter(ItemModifier::incompatibleItems),
            RegistryCodecs.holderSet(Registries.ENCHANTMENT).optionalFieldOf("incompatible_enchantments", HolderSet.empty()).forGetter(ItemModifier::incompatibleEnchantments),
            RegistryCodecs.holderSet(Registries.DATA_COMPONENT_TYPE).optionalFieldOf("components_to_remove", HolderSet.empty()).forGetter(ItemModifier::componentsToRemove),
            ModifierEffect.CODEC.listOf().optionalFieldOf("effects", List.of()).forGetter(ItemModifier::effects),
            DisplaySettings.CODEC.fieldOf("display").forGetter(ItemModifier::displaySettings)
    ).apply(instance, ItemModifier::new));

    public static final Codec<Holder<ItemModifier>> CODEC = RegistryCodecs.holder(FARegistries.ITEM_MODIFIER, DIRECT_CODEC);

    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<ItemModifier>> STREAM_CODEC = ByteBufCodecs.holderRegistry(FARegistries.ITEM_MODIFIER);

    public ItemModifier {
        effects = List.copyOf(effects);
    }

    public ItemModifier(
            ItemPredicate predicate,
            HolderSet<Item> incompatibleItems,
            HolderSet<Enchantment> incompatibleEnchantments,
            HolderSet<DataComponentType<?>> componentsToRemove,
            DisplaySettings displaySettings
    ) {
        this(predicate, incompatibleItems, incompatibleEnchantments, componentsToRemove, List.of(), displaySettings);
    }

    public void onApplied(ItemStack stack) {
        for (Holder<DataComponentType<?>> component : this.componentsToRemove) {
            stack.remove(component.value());
        }
    }

    public boolean isValidItem(Holder<Item> item) {
        if (item.is(Items.AIR.builtInRegistryHolder()) || this.incompatibleItems.contains(item)) {
            return false;
        }

        if (this.predicate.items().isPresent() && !this.predicate.items().get().contains(item)) {
            return false;
        }

        DataComponentMap components = item.value().components();
        if (components.has(ModDataComponents.ITEM_MODIFIER.get()) || !this.predicate.components().test(components)) {
            return false;
        }

        ItemEnchantments enchantments = components.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        return enchantments.keySet().stream().noneMatch(this::isEnchantmentIncompatible);
    }

    public boolean isValidItem(ItemStack stack) {
        if (stack.isEmpty() || stack.is(this.incompatibleItems) || !this.predicate.test(stack) || ModifierHelper.hasModifier(stack)) {
            return false;
        }

        var enchantments = stack.getTagEnchantments().keySet();

        return enchantments.stream().noneMatch(this::isEnchantmentIncompatible);
    }

    public boolean isEnchantmentIncompatible(Holder<Enchantment> enchantment) {
        return this.incompatibleEnchantments.contains(enchantment);
    }

    public Component getDisplayName(Component baseName) {
        return Component.translatable(ITEM_NAME_FORMAT, this.displaySettings.name(), baseName);
    }

    public <T extends ModifierEffect> Stream<T> getEffects(Class<T> type) {
        return this.effects.stream()
                .filter(type::isInstance)
                .map(type::cast);
    }

    public boolean hasEffect(Class<? extends ModifierEffect> type) {
        return this.effects.stream().anyMatch(type::isInstance);
    }

    @Override
    public void addToTooltip(Item.TooltipContext context, Consumer<Component> consumer, TooltipFlag flag, DataComponentGetter components) {
        if (components.get(DataComponents.CUSTOM_NAME) != null) {
            consumer.accept(Component.translatable(TOOLTIP_KEY, this.displaySettings.name()).withStyle(ChatFormatting.GRAY));
        }
    }

    public record DisplaySettings(Component name, Optional<Identifier> texture) {

        public static final Codec<DisplaySettings> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ComponentSerialization.CODEC.fieldOf("name").forGetter(DisplaySettings::name),
                Identifier.CODEC.optionalFieldOf("texture").forGetter(DisplaySettings::texture)
        ).apply(instance, DisplaySettings::new));

        public DisplaySettings(Component name, Identifier texture) {
            this(name, Optional.of(texture));
        }
    }
}
