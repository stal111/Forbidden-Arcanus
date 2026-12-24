package com.stal111.forbidden_arcanus.common.item.enhancer;

import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;

import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;

public record EnhancerRequirement(List<Holder<EnhancerDefinition>> values) implements Iterable<Holder<EnhancerDefinition>> {

    public static final EnhancerRequirement NONE = new EnhancerRequirement(List.of());

    public static final Codec<EnhancerRequirement> CODEC = ExtraCodecs.compactListCodec(EnhancerDefinition.CODEC)
            .xmap(EnhancerRequirement::new, EnhancerRequirement::values);

    public static final StreamCodec<RegistryFriendlyByteBuf, EnhancerRequirement> STREAM_CODEC = EnhancerDefinition.STREAM_CODEC
            .apply(ByteBufCodecs.list())
            .map(EnhancerRequirement::new, EnhancerRequirement::values);

    public static EnhancerRequirement of(Holder<EnhancerDefinition> enhancer) {
        return new EnhancerRequirement(List.of(enhancer));
    }

    public static EnhancerRequirement allOf(List<Holder<EnhancerDefinition>> enhancers) {
        return enhancers.isEmpty() ? NONE : new EnhancerRequirement(List.copyOf(enhancers));
    }

    public boolean matches(HolderSet<EnhancerDefinition> present) {
        return this.values.stream().allMatch(present::contains);
    }

    public Holder<EnhancerDefinition> get(int index) {
        return this.values.get(index);
    }

    public Stream<Holder<EnhancerDefinition>> stream() {
        return this.values.stream();
    }

    @Override
    public Iterator<Holder<EnhancerDefinition>> iterator() {
        return this.values.iterator();
    }

    public int size() {
        return this.values.size();
    }

    public boolean isEmpty() {
        return this.values.isEmpty();
    }
}
