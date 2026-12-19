package com.stal111.forbidden_arcanus.common.item.wand;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.stal111.forbidden_arcanus.core.registry.FARegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

public record WandMaterial(WandPartType wandPart, ResourceLocation texture, WandMaterialStats stats) {

    public static final Codec<WandMaterial> DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            WandPartType.CODEC.fieldOf("part").forGetter(WandMaterial::wandPart),
            ResourceLocation.CODEC.fieldOf("texture").forGetter(WandMaterial::texture),
            WandMaterialStats.CODEC.codec().optionalFieldOf("stats", WandMaterialStats.NONE).forGetter(WandMaterial::stats)
    ).apply(instance, WandMaterial::new));

    public static final Codec<ResourceKey<WandMaterial>> KEY_CODEC = ResourceKey.codec(FARegistries.WAND_MATERIAL);
}
