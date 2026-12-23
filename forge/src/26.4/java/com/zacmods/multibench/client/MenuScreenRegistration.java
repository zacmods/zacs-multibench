package com.zacmods.multibench.client;

import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;

import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;

import com.zacmods.multibench.MultibenchMod;
import com.zacmods.multibench.WorkstationsMenu;

/**
 * Minecraft 26.4 version: menu screens became a client registry, so the screen is registered under
 * the same name as its menu type ("workstations"). Forge fills client registries the same way as
 * the game's other registries.
 */
final class MenuScreenRegistration {
	private static final DeferredRegister<MenuScreens.ScreenConstructor<?, ?>> MENU_SCREENS =
			DeferredRegister.create(ClientRegistries.MENU_SCREEN, MultibenchMod.MOD_ID);

	static {
		MENU_SCREENS.register("workstations", () -> (MenuScreens.ScreenConstructor<WorkstationsMenu, WorkstationsScreen>) WorkstationsScreen::new);
	}

	private MenuScreenRegistration() {
	}

	static void register(BusGroup modBus) {
		MENU_SCREENS.register(modBus);
	}
}
