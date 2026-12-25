package com.zacmods.multibench;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * The Workstations page: one slot per workstation, plus the player's inventory.
 * Each slot takes only its own workstation block, one at a time.
 */
public class WorkstationsMenu extends AbstractContainerMenu implements MultibenchMenu {
	public static final int SLOTS_X = 26;
	public static final int SLOTS_Y = 35;

	private static final int PLAYER_START = Station.SLOT_COUNT;
	private static final int PLAYER_END = PLAYER_START + 36;

	private final Container stations;
	private final BlockPos pos;

	/** Client side. */
	public WorkstationsMenu(int containerId, Inventory inventory) {
		this(containerId, inventory, new SimpleContainer(Station.SLOT_COUNT), BlockPos.ZERO);
	}

	/** Server side. */
	public WorkstationsMenu(int containerId, Inventory inventory, MultibenchBlockEntity bench) {
		this(containerId, inventory, bench, bench.getBlockPos());
	}

	private WorkstationsMenu(int containerId, Inventory inventory, Container stations, BlockPos pos) {
		super(MultibenchMod.WORKSTATIONS_MENU.get(), containerId);
		this.stations = stations;
		this.pos = pos;

		for (int i = 0; i < Station.SLOT_COUNT; i++) {
			addSlot(new StationSlot(stations, i, SLOTS_X + i * 18, SLOTS_Y));
		}

		for (int row = 0; row < 3; row++) {
			for (int column = 0; column < 9; column++) {
				addSlot(new Slot(inventory, 9 + row * 9 + column, 8 + column * 18, 84 + row * 18));
			}
		}

		for (int column = 0; column < 9; column++) {
			addSlot(new Slot(inventory, column, 8 + column * 18, 142));
		}
	}

	/** Bit mask of the stations available, read from the slots (works on the client too). */
	public int installedMask() {
		int mask = Station.CRAFTING.bit() | Station.MANAGE.bit();

		for (int i = 0; i < Station.SLOT_COUNT; i++) {
			if (!stations.getItem(i).isEmpty()) {
				mask |= Station.forSlot(i).bit();
			}
		}

		return mask;
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		Slot slot = slots.get(index);

		if (!slot.hasItem()) {
			return ItemStack.EMPTY;
		}

		ItemStack stack = slot.getItem();
		ItemStack original = stack.copy();

		if (index < PLAYER_START) {
			if (!moveItemStackTo(stack, PLAYER_START, PLAYER_END, true)) {
				return ItemStack.EMPTY;
			}
		} else {
			Station station = Station.forItem(stack);

			if (station == null || !moveItemStackTo(stack, station.slot(), station.slot() + 1, false)) {
				return ItemStack.EMPTY;
			}
		}

		if (stack.isEmpty()) {
			slot.set(ItemStack.EMPTY);
		} else {
			slot.setChanged();
		}

		return original;
	}

	@Override
	public boolean stillValid(Player player) {
		return stations.stillValid(player);
	}

	@Override
	public BlockPos multibenchPos() {
		return pos;
	}

	/** Takes only its own workstation, one at a time. */
	public static final class StationSlot extends Slot {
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
}
