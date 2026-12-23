package com.zacmods.multibench;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * A Workstations-page slot. Takes only its own workstation, one at a time.
 *
 * <p>Minecraft 26.1 to 26.3 version: slots have no section yet.
 */
public final class StationSlot extends Slot {
	private final Station station;

	StationSlot(Container container, int slot, int x, int y) {
		super(container, slot, x, y);
		this.station = Station.forSlot(slot);
	}

	public Station station() {
		return station;
	}

	@Override
	public boolean mayPlace(ItemStack stack) {
		return station.accepts(stack);
	}

	@Override
	public int getMaxStackSize() {
		return 1;
	}
}
