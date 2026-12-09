package com.stal111.forbidden_arcanus.common.block.entity.magiccircle;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.stal111.forbidden_arcanus.core.registry.FARegistries;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.resources.Identifier;

/**
 * @author stal111
 * @since 14.04.2024
 */
public record MagicCircleType(Identifier innerTexture, Identifier outerTexture) {

    public static final Codec<MagicCircleType> DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Identifier.CODEC.fieldOf("inner_texture").forGetter(MagicCircleType::innerTexture),
            Identifier.CODEC.fieldOf("outer_texture").forGetter(MagicCircleType::outerTexture)
    ).apply(instance, MagicCircleType::new));

    public static final Codec<Holder<MagicCircleType>> CODEC = RegistryCodecs.holder(FARegistries.MAGIC_CIRCLE, DIRECT_CODEC);
}
