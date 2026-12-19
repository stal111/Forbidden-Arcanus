package com.stal111.forbidden_arcanus.util.compat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;

import java.util.Optional;

public record ValueInput(CompoundTag tag, HolderLookup.Provider registries) {

    public static ValueInput of(CompoundTag tag, HolderLookup.Provider registries) {
        return new ValueInput(tag, registries);
    }

    public DynamicOps<Tag> ops() {
        return this.registries.createSerializationContext(NbtOps.INSTANCE);
    }

    public Optional<ValueInput> child(String key) {
        return this.tag.contains(key, Tag.TAG_COMPOUND) ? Optional.of(new ValueInput(this.tag.getCompound(key), this.registries)) : Optional.empty();
    }

    public ValueInput childOrEmpty(String key) {
        return new ValueInput(this.tag.getCompound(key), this.registries);
    }

    public <T> Optional<T> read(String key, Codec<T> codec) {
        Tag value = this.tag.get(key);
        return value == null ? Optional.empty() : codec.parse(this.ops(), value).result();
    }

    public int getIntOr(String key, int fallback) {
        return this.tag.contains(key, Tag.TAG_ANY_NUMERIC) ? this.tag.getInt(key) : fallback;
    }

    public boolean getBooleanOr(String key, boolean fallback) {
        return this.tag.contains(key) ? this.tag.getBoolean(key) : fallback;
    }

    public float getFloatOr(String key, float fallback) {
        return this.tag.contains(key, Tag.TAG_ANY_NUMERIC) ? this.tag.getFloat(key) : fallback;
    }

    public long getLongOr(String key, long fallback) {
        return this.tag.contains(key, Tag.TAG_ANY_NUMERIC) ? this.tag.getLong(key) : fallback;
    }

    public String getStringOr(String key, String fallback) {
        return this.tag.contains(key, Tag.TAG_STRING) ? this.tag.getString(key) : fallback;
    }

    public Optional<int[]> getIntArray(String key) {
        return this.tag.contains(key, Tag.TAG_INT_ARRAY) ? Optional.of(this.tag.getIntArray(key)) : Optional.empty();
    }

    public HolderLookup.Provider lookup() {
        return this.registries;
    }
}
