package com.stal111.forbidden_arcanus.common.item.enhancer;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.stal111.forbidden_arcanus.common.item.enhancer.effect.EnhancerEffect;
import com.stal111.forbidden_arcanus.core.registry.FARegistries;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Validatable;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * @author stal111
 * @since 2023-02-19
 */
public record EnhancerDefinition(Map<EnhancerTarget, Component> description, Holder<Item> displayItem, List<EnhancerEffect> effects) implements TooltipProvider {

    private static final Component ENHANCER_COMPONENT = Component.translatable("item.forbidden_arcanus.enhancer").withStyle(ChatFormatting.GOLD);
    private static final ChatFormatting DESCRIPTION_FORMAT = ChatFormatting.BLUE;

    public static final Codec<EnhancerDefinition> DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.simpleMap(EnhancerTarget.CODEC, ComponentSerialization.CODEC, StringRepresentable.keys(EnhancerTarget.values())).fieldOf("description").forGetter(EnhancerDefinition::description),
            Item.CODEC.fieldOf("display_item").forGetter(EnhancerDefinition::displayItem),
            EnhancerEffect.CODEC.listOf()
                    .validate(Validatable.listValidatorForContext(EnhancerHelper.CONTEXT_PARAM_SET))
                    .fieldOf("effects")
                    .forGetter(EnhancerDefinition::effects)
    ).apply(instance, EnhancerDefinition::new));

    public static final Codec<Holder<EnhancerDefinition>> CODEC = RegistryCodecs.holder(FARegistries.ENHANCER_DEFINITION, DIRECT_CODEC);

    public static final Codec<EnhancerDefinition> NETWORK_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.simpleMap(EnhancerTarget.CODEC, ComponentSerialization.CODEC, StringRepresentable.keys(EnhancerTarget.values())).fieldOf("description").forGetter(EnhancerDefinition::description),
            Item.CODEC.fieldOf("display_item").forGetter(EnhancerDefinition::displayItem)
    ).apply(instance, (description, item) -> {
        return new EnhancerDefinition(description, item, ImmutableList.of());
    }));

    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<EnhancerDefinition>> STREAM_CODEC = ByteBufCodecs.holderRegistry(FARegistries.ENHANCER_DEFINITION);

    public static EnhancerDefinition create(Map<EnhancerTarget, Component> description, Item item, EnhancerEffect... effects) {
        return new EnhancerDefinition(description, BuiltInRegistries.ITEM.wrapAsHolder(item), List.of(effects));
    }

    public Stream<EnhancerEffect> getEffects(LootContext context) {
        return this.effects.stream().flatMap(effect -> effect.resolve(context));
    }

    public <T> Stream<T> getEffects(LootContext context, Class<T> type) {
        return this.getEffects(context)
                .filter(type::isInstance)
                .map(type::cast);
    }

    @Override
    public void addToTooltip(Item.TooltipContext context, Consumer<Component> consumer, TooltipFlag flag, DataComponentGetter components) {
        consumer.accept(ENHANCER_COMPONENT);

        if (this.description.isEmpty()) {
            return;
        }

        consumer.accept(CommonComponents.EMPTY);

        for (EnhancerTarget target : EnhancerTarget.values()) {
            Component targetDescription = this.description.get(target);

            if (targetDescription != null) {
                consumer.accept(target.getTitle());
                consumer.accept(CommonComponents.space().append(targetDescription).withStyle(DESCRIPTION_FORMAT));
            }
        }
    }
}
