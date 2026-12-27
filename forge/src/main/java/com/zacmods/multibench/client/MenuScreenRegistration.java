package com.zacmods.multibench.client;

import net.minecraft.client.gui.screens.MenuScreens;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import com.zacmods.multibench.MultibenchMod;

/**
 * Menu screens live in a plain map. Forge's access transformer
 * makes {@link MenuScreens#register} public; it runs on the main thread because the map isn't
 * thread-safe and client set-up runs mods in parallel.
 */
final class MenuScreenRegistration {
	private MenuScreenRegistration() {
	}

	static void register(IEventBus modBus) {
		modBus.addListener(MenuScreenRegistration::registerScreens);
	}

	private static void registerScreens(FMLClientSetupEvent event) {
		event.enqueueWork(() -> MenuScreens.register(MultibenchMod.WORKSTATIONS_MENU.get(), WorkstationsScreen::new));
	}
}
