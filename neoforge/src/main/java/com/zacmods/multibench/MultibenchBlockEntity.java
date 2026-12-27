package com.zacmods.multibench;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Holds the workstation blocks put into a Multibench (one slot each, see {@link Station#slot()})
 * and remembers which station was used last, so the bench reopens on it. When the bench is
 * broken, the workstations stay inside the dropped item.
 *
 * <p>Hoppers can't reach the slots: workstations only go in and out by hand.
 */
public class MultibenchBlockEntity extends BlockEntity implements WorldlyContainer {
	private static final int[] NO_SLOTS = new int[0];

	private final NonNullList<ItemStack> items = NonNullList.withSize(Station.SLOT_COUNT, ItemStack.EMPTY);
	private Station lastStation = Station.CRAFTING;

	public MultibenchBlockEntity(BlockPos pos, BlockState state) {
		super(MultibenchMod.BLOCK_ENTITY.get(), pos, state);
	}

	// ---------------------------------------------------------------- stations

	public boolean has(Station station) {
		return station != null && (station.builtIn() || !items.get(station.slot()).isEmpty());
	}

	/** Bit mask of every station this bench can be right now. */
	public int installedMask() {
		int mask = 0;

		for (Station station : Station.values()) {
			if (has(station)) {
				mask |= station.bit();
			}
		}

		return mask;
	}

	public Station lastStation() {
		return has(lastStation) ? lastStation : Station.CRAFTING;
	}

	public void setLastStation(Station station) {
		if (station != Station.MANAGE && station != lastStation) {
			lastStation = station;
			setChanged();
		}
	}

	/**
	 * Puts one of {@code stack} in, if it's a workstation and that slot is empty.
	 * Returns true if it went in. The caller takes the item from the player.
	 */
	public boolean tryInstall(ItemStack stack) {
		Station station = Station.forItem(stack);

		if (station == null || has(station)) {
			return false;
		}

		setItem(station.slot(), stack.copyWithCount(1));
		return true;
	}

	/**
	 * The anvil inside wears down like a placed one: anvil, chipped, damaged, gone.
	 * Returns true if it broke.
	 */
	public boolean damageAnvil() {
		int slot = Station.ANVIL.slot();
		ItemStack anvil = items.get(slot);

		if (anvil.is(Items.ANVIL)) {
			setItem(slot, new ItemStack(Items.CHIPPED_ANVIL));
		} else if (anvil.is(Items.CHIPPED_ANVIL)) {
			setItem(slot, new ItemStack(Items.DAMAGED_ANVIL));
		} else if (anvil.is(Items.DAMAGED_ANVIL)) {
			setItem(slot, ItemStack.EMPTY);
			return true;
		}

		return false;
	}

	// ---------------------------------------------------------------- saving

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		ContainerHelper.saveAllItems(tag, items, registries);
		tag.putInt("last_station", lastStation.ordinal());
	}

	@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		items.clear();
		ContainerHelper.loadAllItems(tag, items, registries);
		Station station = Station.byId(tag.getIntOr("last_station", 0));
		lastStation = station != null && station != Station.MANAGE ? station : Station.CRAFTING;
	}

	// ---------------------------------------------------------------- carrying it

	/*
	 * Like a shulker box: breaking the bench gives an item that still holds its workstations
	 * (the loot table copies this component), and placing that item puts them back in.
	 */

	@Override
	protected void applyImplicitComponents(DataComponentGetter components) {
		super.applyImplicitComponents(components);
		items.clear();
		components.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(items);

		// Only the right workstation in each slot, one of it. (An item made with commands could hold anything.)
		for (int slot = 0; slot < items.size(); slot++) {
			ItemStack stack = items.get(slot);

			if (!Station.forSlot(slot).accepts(stack)) {
				items.set(slot, ItemStack.EMPTY);
			} else if (stack.getCount() > 1) {
				items.set(slot, stack.copyWithCount(1));
			}
		}
	}

	@Override
	protected void collectImplicitComponents(DataComponentMap.Builder builder) {
		super.collectImplicitComponents(builder);
		builder.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));
	}

	/**
	 * Minecraft spills the contents of any block that holds items when it's removed. Shulker boxes
	 * turn that off, and so does the Multibench: the workstations leave inside the dropped item.
	 */
	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
	}

	@Override
	public void removeComponentsFromTag(CompoundTag tag) {
		super.removeComponentsFromTag(tag);
		tag.remove("Items");
	}

	// ---------------------------------------------------------------- container

	@Override
	public int getContainerSize() {
		return Station.SLOT_COUNT;
	}

	@Override
	public boolean isEmpty() {
		for (ItemStack stack : items) {
			if (!stack.isEmpty()) {
				return false;
			}
		}

		return true;
	}

	@Override
	public ItemStack getItem(int slot) {
		return slot >= 0 && slot < items.size() ? items.get(slot) : ItemStack.EMPTY;
	}

	@Override
	public ItemStack removeItem(int slot, int amount) {
		ItemStack removed = ContainerHelper.removeItem(items, slot, amount);

		if (!removed.isEmpty()) {
			setChanged();
		}

		return removed;
	}

	@Override
	public ItemStack removeItemNoUpdate(int slot) {
		return ContainerHelper.takeItem(items, slot);
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		if (slot < 0 || slot >= items.size()) {
			return;
		}

		items.set(slot, stack);
		setChanged();
	}

	@Override
	public int getMaxStackSize() {
		return 1;
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		Station station = Station.forSlot(slot);
		return station != null && station.accepts(stack);
	}

	@Override
	public boolean stillValid(Player player) {
		return net.minecraft.world.Container.stillValidBlockEntity(this, player);
	}

	@Override
	public void clearContent() {
		items.clear();
		setChanged();
	}

	@Override
	public int[] getSlotsForFace(Direction side) {
		return NO_SLOTS;
	}

	@Override
	public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
		return false;
	}

	@Override
	public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
		return false;
	}
}
