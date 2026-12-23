package com.stal111.forbidden_arcanus.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;

public sealed interface IntModifier {

    MapCodec<IntModifier> MAP_CODEC = Type.CODEC.dispatchMap("operation", IntModifier::type, Type::codec);

    int apply(int base);

    Type type();

    record Add(int value) implements IntModifier {

        public static final MapCodec<Add> CODEC = Codec.INT.fieldOf("value").xmap(Add::new, Add::value);

        @Override
        public int apply(int base) {
            return base + this.value;
        }

        @Override
        public Type type() {
            return Type.ADD;
        }
    }

    record Multiply(float value) implements IntModifier {

        public static final MapCodec<Multiply> CODEC = ExtraCodecs.POSITIVE_FLOAT.fieldOf("value").xmap(Multiply::new, Multiply::value);

        @Override
        public int apply(int base) {
            return Math.round(base * this.value);
        }

        @Override
        public Type type() {
            return Type.MULTIPLY;
        }
    }

    record Set(int value) implements IntModifier {

        public static final MapCodec<Set> CODEC = ExtraCodecs.NON_NEGATIVE_INT.fieldOf("value").xmap(Set::new, Set::value);

        @Override
        public int apply(int base) {
            return this.value;
        }

        @Override
        public Type type() {
            return Type.SET;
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
