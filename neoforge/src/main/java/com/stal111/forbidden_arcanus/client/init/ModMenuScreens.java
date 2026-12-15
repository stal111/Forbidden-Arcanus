package com.stal111.forbidden_arcanus.client.init;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.client.gui.screen.ClibanoScreen;
import com.stal111.forbidden_arcanus.client.gui.screen.HephaestusForgeScreen;
import com.stal111.forbidden_arcanus.client.gui.screen.research.ResearchScreen;
import com.stal111.forbidden_arcanus.client.gui.screen.wand.WandDeskScreen;
import com.stal111.forbidden_arcanus.common.inventory.ClibanoMenu;
import com.stal111.forbidden_arcanus.common.inventory.HephaestusForgeMenu;
import com.stal111.forbidden_arcanus.common.inventory.research.ResearchDeskMenu;
import com.stal111.forbidden_arcanus.common.inventory.wand.WandDeskMenu;
import com.stal111.forbidden_arcanus.core.init.other.ModMenuTypes;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.valhelsia.valhelsia_core.api.client.registry.helper.MenuScreenRegistryHelper;

import java.util.function.Supplier;

public class ModMenuScreens {

    public static final MenuScreenRegistryHelper HELPER = ForbiddenArcanus.MOD.getClientRegistryManager().getHelper(ClientRegistries.MENU_SCREEN);

    public static final Supplier<MenuScreens.ScreenConstructor<HephaestusForgeMenu, HephaestusForgeScreen>> HEPHAESTUS_FORGE = HELPER.register(ModMenuTypes.HEPHAESTUS_FORGE, HephaestusForgeScreen::new);
    public static final Supplier<MenuScreens.ScreenConstructor<ClibanoMenu, ClibanoScreen>> CLIBANO = HELPER.register(ModMenuTypes.CLIBANO, ClibanoScreen::new);
    public static final Supplier<MenuScreens.ScreenConstructor<ResearchDeskMenu, ResearchScreen>> RESEARCH_DESK = HELPER.register(ModMenuTypes.RESEARCH_DESK, ResearchScreen::new);
    public static final Supplier<MenuScreens.ScreenConstructor<WandDeskMenu, WandDeskScreen>> WAND_DESK = HELPER.register(ModMenuTypes.WAND_DESK, WandDeskScreen::new);

}
