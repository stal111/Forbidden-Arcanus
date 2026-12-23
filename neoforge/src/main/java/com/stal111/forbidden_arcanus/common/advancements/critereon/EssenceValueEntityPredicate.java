package com.stal111.forbidden_arcanus.common.advancements.critereon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.stal111.forbidden_arcanus.common.essence.EssenceHelper;
import com.stal111.forbidden_arcanus.common.essence.EssenceType;
import com.stal111.forbidden_arcanus.common.essence.EssenceTypePredicate;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.advancements.predicates.entity.EntitySubPredicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public record EssenceValueEntityPredicate(EssenceTypePredicate essenceType, MinMaxBounds.Ints amount) implements EntitySubPredicate {

    public static final Codec<EssenceValueEntityPredicate> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            EssenceTypePredicate.CODEC.optionalFieldOf("essence_type", EssenceTypePredicate.ALL).forGetter(EssenceValueEntityPredicate::essenceType),
            MinMaxBounds.Ints.CODEC.optionalFieldOf("amount", MinMaxBounds.Ints.ANY).forGetter(EssenceValueEntityPredicate::amount)
    ).apply(instance, EssenceValueEntityPredicate::new));

    public static EssenceValueEntityPredicate of(EssenceType type, MinMaxBounds.Ints amount) {
        return new EssenceValueEntityPredicate(EssenceTypePredicate.of(type), amount);
    }

    public static EssenceValueEntityPredicate atLeast(EssenceType type, int min) {
        return new EssenceValueEntityPredicate(EssenceTypePredicate.of(type), MinMaxBounds.Ints.atLeast(min));
    }

    @Override
    public boolean matches(Entity entity, ServerLevel level, @Nullable Vec3 position) {
        return EssenceHelper.getEssenceAccess(entity)
                .map(provider -> this.essenceType.types().stream().anyMatch(type -> provider.supports(type) && this.amount.matches(provider.getEssenceAmount(type))))
                .orElse(false);
    }
}
