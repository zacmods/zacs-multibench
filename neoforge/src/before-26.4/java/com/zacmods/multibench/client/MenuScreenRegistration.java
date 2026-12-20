package com.zacmods.multibench.client;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

import com.zacmods.multibench.MultibenchMod;

/** Minecraft 26.1 to 26.3 version: menu screens are registered through NeoForge's event. */
final class MenuScreenRegistration {
	private MenuScreenRegistration() {
	}

	static void register(IEventBus modBus) {
		modBus.addListener(MenuScreenRegistration::registerScreens);
	}

	private static void registerScreens(RegisterMenuScreensEvent event) {
		event.register(MultibenchMod.WORKSTATIONS_MENU.get(), WorkstationsScreen::new);
	}
}
