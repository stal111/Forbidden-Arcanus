package com.stal111.forbidden_arcanus.client;

import com.stal111.forbidden_arcanus.client.init.*;
import net.minecraft.client.core.registries.ClientRegistries;
import net.valhelsia.valhelsia_core.api.client.registry.ClientRegistryCollector;

public class ModClientRegistryCollector extends ClientRegistryCollector {

    public ModClientRegistryCollector(String modId) {
        super(modId);
    }

    @Override
    protected void collectHelpers() {
        this.addBlockEntityRendererHelper(ModBlockEntityRenderers.class);
        this.addEntityRendererHelper(ModEntityRenderers.class);
        this.addParticleProviderHelper(ModParticleProviders.class);
        this.addMenuScreenHelper(ModMenuScreens.class);
        this.addHelper(ClientRegistries.ITEM_MODEL_TYPE, ModItemModels.class);
        this.addHelper(ClientRegistries.CONDITIONAL_ITEM_MODEL_PROPERTY_TYPE, ModConditionalItemModelProperties.class);
        this.addHelper(ClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE, ModRangeSelectItemModelProperties.class);
        this.addHelper(ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, ModSpecialModelRenderers.class);
        this.addHelper(FAClientRegistries.FLYING_LABEL, ModFlyingLabels.class);
    }
}
