package com.zacmods.multibench.client;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;

import com.zacmods.multibench.MultibenchMod;

/**
 * Minecraft 26.4 version: menu screens became a client registry, so the screen is registered under
 * the same name as its menu type ("workstations").
 */
final class MenuScreenRegistration {
	private static final DependentDeferredRegister.MenuScreen MENU_SCREENS = DependentDeferredRegister.createMenuScreens(MultibenchMod.MOD_ID);

	private MenuScreenRegistration() {
	}

	static void register(IEventBus modBus) {
		MENU_SCREENS.registerScreen(MultibenchMod.WORKSTATIONS_MENU, WorkstationsScreen::new);
		MENU_SCREENS.register(modBus);
	}
}
