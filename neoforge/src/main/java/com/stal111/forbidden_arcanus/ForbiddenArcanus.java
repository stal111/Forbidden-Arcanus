package com.stal111.forbidden_arcanus;

import com.stal111.forbidden_arcanus.client.ClientSetup;
import com.stal111.forbidden_arcanus.client.ModClientRegistryCollector;
import com.stal111.forbidden_arcanus.common.CommonSetup;
import com.stal111.forbidden_arcanus.core.config.Config;
import com.stal111.forbidden_arcanus.core.registry.ModRegistryCollector;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.flag.FeatureFlag;
import net.minecraft.world.flag.FeatureFlags;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.valhelsia.valhelsia_core.api.common.registry.RegistryManager;
import net.valhelsia.valhelsia_core.core.ModDefinition;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(ForbiddenArcanus.MOD_ID)
public final class ForbiddenArcanus {

	public static final String MOD_ID = "forbidden_arcanus";
	public static final Logger LOGGER = LogManager.getLogger(ForbiddenArcanus.MOD_ID);

	public static final ModDefinition MOD = ModDefinition.of(ForbiddenArcanus.MOD_ID);
	public static final RegistryManager REGISTRY_MANAGER = MOD.getRegistryManager();

	public static final FeatureFlag PREVIEW = FeatureFlags.REGISTRY.getFlag(ForbiddenArcanus.identifier("preview"));

	public ForbiddenArcanus(IEventBus modEventBus, ModContainer modContainer) {
		MOD.configure()
				.addRegistryCollector(ModRegistryCollector::new)
				.addEventHandler(new ModEventHandler(modEventBus))
				.addCommonSetup(CommonSetup::new)
				.addClientSetup(() -> helper -> new ClientSetup(helper, modEventBus))
				.addClientRegistryCollector(() -> ModClientRegistryCollector::new)
				.register();

		modContainer.registerConfig(ModConfig.Type.CLIENT, Config.CLIENT_CONFIG);
		modContainer.registerConfig(ModConfig.Type.SYNCED, Config.COMMON_CONFIG);
	}

	public static Identifier identifier(String path) {
		return Identifier.fromNamespaceAndPath(ForbiddenArcanus.MOD_ID, path);
	}

    public static ClientAsset.ResourceTexture clientAsset(String path) {
        return new ClientAsset.ResourceTexture(ForbiddenArcanus.identifier(path));
    }
}
