package com.stal111.forbidden_arcanus.util.compat;

import com.mojang.serialization.Codec;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import org.jetbrains.annotations.Nullable;

public record ValueOutput(CompoundTag tag, HolderLookup.Provider registries) {

    public static ValueOutput of(CompoundTag tag, HolderLookup.Provider registries) {
        return new ValueOutput(tag, registries);
    }

    public ValueOutput child(String key) {
        CompoundTag child = new CompoundTag();
        this.tag.put(key, child);
        return new ValueOutput(child, this.registries);
    }

    public <T> void store(String key, Codec<T> codec, T value) {
        codec.encodeStart(this.registries.createSerializationContext(NbtOps.INSTANCE), value).result().ifPresent(encoded -> this.tag.put(key, encoded));
    }

    public <T> void storeNullable(String key, Codec<T> codec, @Nullable T value) {
        if (value != null) {
            this.store(key, codec, value);
        }
    }

    public void putInt(String key, int value) {
        this.tag.putInt(key, value);
    }

    public void putIntArray(String key, int[] value) {
        this.tag.putIntArray(key, value);
    }

    public void putBoolean(String key, boolean value) {
        this.tag.putBoolean(key, value);
    }

    public void putFloat(String key, float value) {
        this.tag.putFloat(key, value);
    }

    public void putLong(String key, long value) {
        this.tag.putLong(key, value);
    }

    public void putString(String key, String value) {
        this.tag.putString(key, value);
    }

    public HolderLookup.Provider lookup() {
        return this.registries;
    }
}
