package com.stal111.forbidden_arcanus.common.essence;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Unit;

import java.util.*;
import java.util.function.Predicate;

public record EssenceTypePredicate(Set<EssenceType> types) implements Predicate<EssenceType> {

    public static final EssenceTypePredicate ALL = new EssenceTypePredicate(Collections.unmodifiableSet(EnumSet.allOf(EssenceType.class)));

    private static final Codec<Unit> ALL_CODEC = Codec.STRING.validate(
            s -> s.equals("all") ? DataResult.success(s) : DataResult.error(() -> "Expected 'all', got '" + s + "'")
    ).xmap(_ -> Unit.INSTANCE, _ -> "all");

    private static final Codec<Set<EssenceType>> SET_CODEC = ExtraCodecs.compactListCodec(EssenceType.CODEC)
            .validate(list -> list.isEmpty() ? DataResult.error(() -> "Essence type list cannot be empty") : DataResult.success(list))
            .xmap(list -> Collections.unmodifiableSet(EnumSet.copyOf(list)), List::copyOf);

    public static final Codec<EssenceTypePredicate> CODEC = Codec.either(ALL_CODEC, SET_CODEC).xmap(
            either -> either.map(_ -> ALL, EssenceTypePredicate::new),
            predicate -> predicate.types.size() == EssenceType.values().length
                    ? Either.left(Unit.INSTANCE)
                    : Either.right(predicate.types)
    );

    public static EssenceTypePredicate of(EssenceType... types) {
        if (types.length == 0) {
            throw new IllegalArgumentException("At least one EssenceType is required");
        }

        EnumSet<EssenceType> set = EnumSet.copyOf(Arrays.asList(types));
        return set.size() == EssenceType.values().length ? ALL : new EssenceTypePredicate(Collections.unmodifiableSet(set));
    }

    @Override
    public boolean test(EssenceType type) {
        return this.types.contains(type);
    }
}
