package com.stal111.forbidden_arcanus.client;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.client.gui.label.FlyingLabel;
import com.stal111.forbidden_arcanus.client.gui.overlay.FlyingLabelOverlay;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.registries.RegistryBuilder;

public final class FAClientRegistries {

    public static final ResourceKey<Registry<FlyingLabel<?>>> FLYING_LABEL = createRegistryKey("flying_label");

    public static final Registry<FlyingLabel<?>> FLYING_LABEL_REGISTRY = new RegistryBuilder<>(FLYING_LABEL)
            .onBake(FlyingLabelOverlay::bake)
            .create();

    private FAClientRegistries() {
    }

    private static <T> ResourceKey<Registry<T>> createRegistryKey(String name) {
        return ResourceKey.createRegistryKey(ClientRegistries.ROOT_REGISTRY_NAME, ForbiddenArcanus.identifier(name));
    }
}
