package com.stal111.forbidden_arcanus.common.item.wand;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record WandMaterialStats(float damage, float projectileSpeed, float accuracy) {

    public static final WandMaterialStats NONE = new WandMaterialStats(0.0F, 0.0F, 0.0F);

    public static final MapCodec<WandMaterialStats> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.FLOAT.optionalFieldOf("damage", 0.0F).forGetter(WandMaterialStats::damage),
            Codec.FLOAT.optionalFieldOf("projectile_speed", 0.0F).forGetter(WandMaterialStats::projectileSpeed),
            Codec.FLOAT.optionalFieldOf("accuracy", 0.0F).forGetter(WandMaterialStats::accuracy)
    ).apply(instance, WandMaterialStats::new));

    public WandMaterialStats plus(WandMaterialStats other) {
        return new WandMaterialStats(this.damage + other.damage, this.projectileSpeed + other.projectileSpeed, this.accuracy + other.accuracy);
    }
}
