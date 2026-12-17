package com.stal111.forbidden_arcanus.common.item.wand;

import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

public enum WandPartType implements StringRepresentable {
    POMMEL("pommel"),
    TRANSITION("transition");

    public static final StringRepresentable.EnumCodec<WandPartType> CODEC = StringRepresentable.fromEnum(WandPartType::values);

    private final String name;

    WandPartType(String name) {
        this.name = name;
    }

    @Override
    public @NotNull String getSerializedName() {
        return this.name;
    }
}
