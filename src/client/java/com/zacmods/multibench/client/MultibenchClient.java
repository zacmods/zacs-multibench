package com.zacmods.multibench.client;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.WritableRegistry;
import net.minecraft.world.inventory.AbstractContainerMenu;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;

import com.zacmods.multibench.MultibenchMod;
import com.zacmods.multibench.Station;
import com.zacmods.multibench.StationOpenedPayload;

/**
 * Adds the station tabs to the vanilla screens (crafting, stonecutter, anvil...) when they were
 * opened from a Multibench.
 *
 * <p>The server sends {@link StationOpenedPayload} right before it opens the screen. The next
 * container screen of the matching type is the bench's, and keeps its tabs until it closes.
 */
public class MultibenchClient implements ClientModInitializer {
	private static StationOpenedPayload pending;
	private static StationOpenedPayload bound;
	private static int boundContainerId = -1;

	@Override
	@SuppressWarnings("unchecked")
	public void onInitializeClient() {
		MenuScreens.register((WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>) BuiltInClientRegistries.MENU_SCREEN,
				MultibenchMod.WORKSTATIONS_MENU, WorkstationsScreen::new);

		ClientPlayNetworking.registerGlobalReceiver(StationOpenedPayload.TYPE, (payload, context) -> pending = payload);

		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			if (!(screen instanceof AbstractContainerScreen<?> containerScreen) || screen instanceof WorkstationsScreen) {
				return;
			}

			AbstractContainerMenu menu = containerScreen.getMenu();

			if (pending != null) {
				Station station = Station.byId(pending.station());

				if (station != null && isType(menu, station)) {
					bound = pending;
					boundContainerId = menu.containerId;
				}

				pending = null;
			}

			// Init runs again when the window is resized, so this re-adds the tabs each time.
			if (bound != null && boundContainerId == menu.containerId) {
				Station station = Station.byId(bound.station());
				int mask = bound.mask();
				StationTabs tabs = new StationTabs(containerScreen, station, () -> mask);
				Screens.getWidgets(screen).addAll(tabs.widgets());

				int containerId = menu.containerId;
				ScreenEvents.remove(screen).register(removed -> {
					if (boundContainerId == containerId) {
						bound = null;
						boundContainerId = -1;
					}
				});
			}
		});
	}

	private static boolean isType(AbstractContainerMenu menu, Station station) {
		try {
			return menu.getType() == station.menuType();
		} catch (UnsupportedOperationException e) {
			return false;
		}
	}
}
