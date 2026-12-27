package com.zacmods.multibench;

import java.util.List;

import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Everything the Multibench can be. Crafting is built in. The Workstations page (MANAGE) is where
 * the others are put in and taken out. Each of the others needs its own block inside the bench.
 *
 * <p>The order here is the order of the tabs, and the ordinal is the id sent over the network.
 */
public enum Station {
	CRAFTING("container.crafting"),
	STONECUTTER("container.stonecutter", Items.STONECUTTER),
	SMITHING("container.upgrade", Items.SMITHING_TABLE),
	LOOM("container.loom", Items.LOOM),
	CARTOGRAPHY("container.cartography_table", Items.CARTOGRAPHY_TABLE),
	GRINDSTONE("container.grindstone_title", Items.GRINDSTONE),
	ANVIL("container.repair", Items.ANVIL, Items.CHIPPED_ANVIL, Items.DAMAGED_ANVIL),
	ENCHANTING("container.enchant", Items.ENCHANTING_TABLE),
	MANAGE("container.zacs_multibench.workstations");

	/** Number of workstation slots inside the bench (every station except CRAFTING and MANAGE). */
	public static final int SLOT_COUNT = 7;

	private static final Station[] VALUES = values();

	private final String titleKey;
	private final List<Item> blocks;

	Station(String titleKey, Item... blocks) {
		this.titleKey = titleKey;
		this.blocks = List.of(blocks);
	}

	/** Crafting and the Workstations page are always there. */
	public boolean builtIn() {
		return blocks.isEmpty();
	}

	/** Slot inside the bench that holds this station's block, or -1 if built in. */
	public int slot() {
		return builtIn() ? -1 : ordinal() - 1;
	}

	/** The station whose block goes in {@code slot}. */
	public static Station forSlot(int slot) {
		return slot >= 0 && slot < SLOT_COUNT ? VALUES[slot + 1] : null;
	}

	/** The station this block item turns on, or null if it isn't one. */
	public static Station forItem(ItemStack stack) {
		for (Station station : VALUES) {
			if (station.accepts(stack)) {
				return station;
			}
		}

		return null;
	}

	public static Station byId(int id) {
		return id >= 0 && id < VALUES.length ? VALUES[id] : null;
	}

	public boolean accepts(ItemStack stack) {
		for (Item item : blocks) {
			if (stack.is(item)) {
				return true;
			}
		}

		return false;
	}

	/** Title of the station's screen. */
	public Component title() {
		return Component.translatable(titleKey);
	}

	/** Item drawn on the station's tab. */
	public ItemStack icon() {
		return switch (this) {
			case CRAFTING -> new ItemStack(Items.CRAFTING_TABLE);
			case MANAGE -> new ItemStack(MultibenchMod.ITEM.get());
			default -> new ItemStack(blocks.getFirst());
		};
	}

	/** The menu type the client sees for this station, used to match a screen to the bench that opened it. */
	public MenuType<?> menuType() {
		return switch (this) {
			case CRAFTING -> MenuType.CRAFTING;
			case STONECUTTER -> MenuType.STONECUTTER;
			case SMITHING -> MenuType.SMITHING;
			case LOOM -> MenuType.LOOM;
			case CARTOGRAPHY -> MenuType.CARTOGRAPHY_TABLE;
			case GRINDSTONE -> MenuType.GRINDSTONE;
			case ANVIL -> MenuType.ANVIL;
			case ENCHANTING -> MenuType.ENCHANTMENT;
			case MANAGE -> MultibenchMod.WORKSTATIONS_MENU.get();
		};
	}

	/** True if the station is available in a bench with this installed-stations bit mask. */
	public boolean isIn(int mask) {
		return (mask & (1 << ordinal())) != 0;
	}

	public int bit() {
		return 1 << ordinal();
	}
}
