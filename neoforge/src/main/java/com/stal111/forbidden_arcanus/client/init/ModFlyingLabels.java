package com.stal111.forbidden_arcanus.client.init;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.client.FAClientRegistries;
import com.stal111.forbidden_arcanus.client.gui.label.EssenceCauldronFlyingLabel;
import com.stal111.forbidden_arcanus.client.gui.label.EssenceStorageFlyingLabel;
import com.stal111.forbidden_arcanus.client.gui.label.FlyingLabel;
import com.stal111.forbidden_arcanus.client.gui.label.MultiblockFlyingLabel;
import com.stal111.forbidden_arcanus.client.gui.label.PedestalFlyingLabel;
import com.stal111.forbidden_arcanus.client.gui.label.QuantumCatcherFlyingLabel;
import net.valhelsia.valhelsia_core.api.common.registry.RegistryEntry;
import net.valhelsia.valhelsia_core.api.common.registry.helper.RegistryHelper;
import net.valhelsia.valhelsia_core.api.client.block.pattern.MultiblockHintManager;

public class ModFlyingLabels {

    public static final RegistryHelper<FlyingLabel<?>> HELPER = ForbiddenArcanus.MOD.getClientRegistryManager().getHelper(FAClientRegistries.FLYING_LABEL);

    public static final RegistryEntry<FlyingLabel<?>, EssenceStorageFlyingLabel> ESSENCE_STORAGE = HELPER.register("essence_storage", EssenceStorageFlyingLabel::new);
    public static final RegistryEntry<FlyingLabel<?>, QuantumCatcherFlyingLabel> QUANTUM_CATCHER = HELPER.register("quantum_catcher", QuantumCatcherFlyingLabel::new);
    public static final RegistryEntry<FlyingLabel<?>, PedestalFlyingLabel> PEDESTAL = HELPER.register("pedestal", PedestalFlyingLabel::new);
    public static final RegistryEntry<FlyingLabel<?>, EssenceCauldronFlyingLabel> ESSENCE_CAULDRON = HELPER.register("essence_cauldron", EssenceCauldronFlyingLabel::new);
    public static final RegistryEntry<FlyingLabel<?>, MultiblockFlyingLabel> MULTIBLOCK = HELPER.register("multiblock", () -> new MultiblockFlyingLabel(MultiblockHintManager.getInstance()));
}
