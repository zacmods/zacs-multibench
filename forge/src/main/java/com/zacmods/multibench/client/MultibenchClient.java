package com.zacmods.multibench.client;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;

import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;

import com.zacmods.multibench.MultibenchNetwork;
import com.zacmods.multibench.Station;
import com.zacmods.multibench.StationOpenedPayload;

/**
 * Client set-up, called from the mod's constructor on the client only. Registers the Workstations
 * screen and adds the station tabs to the vanilla screens (crafting, stonecutter, anvil...) when
 * they were opened from a Multibench.
 *
 * <p>The server sends {@link StationOpenedPayload} right before it opens the screen. The next
 * container screen of the matching type is the bench's, and keeps its tabs until it closes.
 */
public final class MultibenchClient {
	private static StationOpenedPayload pending;
	private static StationOpenedPayload bound;
	private static int boundContainerId = -1;

	private MultibenchClient() {
	}

	public static void init(IEventBus modBus) {
		MenuScreenRegistration.register(modBus);
		MultibenchNetwork.setStationOpenedHandler(payload -> pending = payload);

		MinecraftForge.EVENT_BUS.addListener(MultibenchClient::onScreenInit);
		MinecraftForge.EVENT_BUS.addListener(MultibenchClient::onScreenClosing);
	}

	private static void onScreenInit(ScreenEvent.Init.Post event) {
		if (!(event.getScreen() instanceof AbstractContainerScreen<?> containerScreen) || containerScreen instanceof WorkstationsScreen) {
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
			tabs.widgets().forEach(event::addListener);
		}
	}

	private static void onScreenClosing(ScreenEvent.Closing event) {
		if (bound != null && event.getScreen() instanceof AbstractContainerScreen<?> containerScreen
				&& containerScreen.getMenu().containerId == boundContainerId) {
			bound = null;
			boundContainerId = -1;
		}
	}

	private static boolean isType(AbstractContainerMenu menu, Station station) {
		try {
			return menu.getType() == station.menuType();
		} catch (UnsupportedOperationException e) {
			return false;
		}
	}
}
