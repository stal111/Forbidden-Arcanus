package com.stal111.forbidden_arcanus.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProvider;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import java.util.Comparator;
import java.util.stream.Stream;

public sealed interface IntModifier extends Validatable {

    MapCodec<IntModifier> MAP_CODEC = Type.CODEC.dispatchMap("operation", IntModifier::type, Type::codec);

    int apply(int base, LootContext context);

    Type type();

    static int applyAll(int base, Stream<IntModifier> modifiers, LootContext context) {
        int value = base;

        for (IntModifier modifier : modifiers.sorted(Comparator.comparing(IntModifier::type)).toList()) {
            value = modifier.apply(value, context);
        }

        return value;
    }

    static Add add(int value) {
        return new Add(ContextIntProviders.exactly(value));
    }

    static Add add(Holder<ContextIntProvider> value) {
        return new Add(value);
    }

    static Multiply multiply(float value) {
        return new Multiply(ContextFloatProviders.exactly(value));
    }

    static Multiply multiply(Holder<ContextFloatProvider> value) {
        return new Multiply(value);
    }

    static Set set(int value) {
        return new Set(ContextIntProviders.exactly(value));
    }

    static Set set(Holder<ContextIntProvider> value) {
        return new Set(value);
    }

    record Add(Holder<ContextIntProvider> value) implements IntModifier {

        public static final MapCodec<Add> CODEC = ContextIntProviders.CODEC.fieldOf("value").xmap(Add::new, Add::value);

        @Override
        public int apply(int base, LootContext context) {
            return base + this.value.value().getInt(context);
        }

        @Override
        public Type type() {
            return Type.ADD;
        }

        @Override
        public void validate(ValidationContext context) {
            Validatable.validateHolder(context, "value", this.value);
        }
    }

    record Multiply(Holder<ContextFloatProvider> value) implements IntModifier {

        public static final MapCodec<Multiply> CODEC = ContextFloatProviders.CODEC.fieldOf("value").xmap(Multiply::new, Multiply::value);

        @Override
        public int apply(int base, LootContext context) {
            return Math.round(base * Math.max(0.0F, this.value.value().getFloat(context)));
        }

        @Override
        public Type type() {
            return Type.MULTIPLY;
        }

        @Override
        public void validate(ValidationContext context) {
            Validatable.validateHolder(context, "value", this.value);
        }
    }

    record Set(Holder<ContextIntProvider> value) implements IntModifier {

        public static final MapCodec<Set> CODEC = ContextIntProviders.CODEC.fieldOf("value").xmap(Set::new, Set::value);

        @Override
        public int apply(int base, LootContext context) {
            return Math.max(0, this.value.value().getInt(context));
        }

        @Override
        public Type type() {
            return Type.SET;
        }

        @Override
        public void validate(ValidationContext context) {
            Validatable.validateHolder(context, "value", this.value);
        }
    }

    enum Type implements StringRepresentable {
        ADD("add", Add.CODEC),
        MULTIPLY("multiply", Multiply.CODEC),
        SET("set", Set.CODEC);

        public static final Codec<Type> CODEC = StringRepresentable.fromEnum(Type::values);

        private final String name;
        private final MapCodec<? extends IntModifier> codec;

        Type(String name, MapCodec<? extends IntModifier> codec) {
            this.name = name;
            this.codec = codec;
        }

        public MapCodec<? extends IntModifier> codec() {
            return this.codec;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }
}
