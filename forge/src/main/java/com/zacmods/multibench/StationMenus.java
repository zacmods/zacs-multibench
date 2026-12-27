package com.zacmods.multibench;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.inventory.LoomMenu;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.inventory.StonecutterMenu;
import net.minecraft.world.item.ItemStack;

/**
 * Server-side menus for each station. They are the vanilla menus (so the client shows the normal
 * vanilla screens) with one change: they stay open while the Multibench is there and still holds
 * that station, instead of checking for the vanilla block.
 */
public final class StationMenus {
	/** Level event ids vanilla uses for anvil sounds. */
	private static final int ANVIL_DESTROYED_EVENT = 1029;

	private StationMenus() {
	}

	public static AbstractContainerMenu create(Station station, int containerId, Inventory inventory, MultibenchBlockEntity bench) {
		BlockPos pos = bench.getBlockPos();
		ContainerLevelAccess access = ContainerLevelAccess.create(bench.getLevel(), pos);

		return switch (station) {
			case CRAFTING -> new Crafting(containerId, inventory, access, pos);
			case STONECUTTER -> new Stonecutter(containerId, inventory, access, pos);
			case SMITHING -> new Smithing(containerId, inventory, access, pos);
			case LOOM -> new Loom(containerId, inventory, access, pos);
			case CARTOGRAPHY -> new Cartography(containerId, inventory, access, pos);
			case GRINDSTONE -> new Grindstone(containerId, inventory, access, pos);
			case ANVIL -> new Anvil(containerId, inventory, access, pos);
			case ENCHANTING -> new Enchanting(containerId, inventory, access, pos);
			case MANAGE -> new WorkstationsMenu(containerId, inventory, bench);
		};
	}

	static final class Crafting extends CraftingMenu implements MultibenchMenu {
		private final ContainerLevelAccess bench;
		private final BlockPos pos;

		Crafting(int containerId, Inventory inventory, ContainerLevelAccess bench, BlockPos pos) {
			super(containerId, inventory, bench);
			this.bench = bench;
			this.pos = pos;
		}

		@Override
		public boolean stillValid(Player player) {
			return MultibenchMenu.stillValid(bench, player, Station.CRAFTING);
		}

		@Override
		public BlockPos multibenchPos() {
			return pos;
		}
	}

	static final class Stonecutter extends StonecutterMenu implements MultibenchMenu {
		private final ContainerLevelAccess bench;
		private final BlockPos pos;

		Stonecutter(int containerId, Inventory inventory, ContainerLevelAccess bench, BlockPos pos) {
			super(containerId, inventory, bench);
			this.bench = bench;
			this.pos = pos;
		}

		@Override
		public boolean stillValid(Player player) {
			return MultibenchMenu.stillValid(bench, player, Station.STONECUTTER);
		}

		@Override
		public BlockPos multibenchPos() {
			return pos;
		}
	}

	static final class Smithing extends SmithingMenu implements MultibenchMenu {
		private final ContainerLevelAccess bench;
		private final BlockPos pos;

		Smithing(int containerId, Inventory inventory, ContainerLevelAccess bench, BlockPos pos) {
			super(containerId, inventory, bench);
			this.bench = bench;
			this.pos = pos;
		}

		@Override
		public boolean stillValid(Player player) {
			return MultibenchMenu.stillValid(bench, player, Station.SMITHING);
		}

		@Override
		public BlockPos multibenchPos() {
			return pos;
		}
	}

	static final class Loom extends LoomMenu implements MultibenchMenu {
		private final ContainerLevelAccess bench;
		private final BlockPos pos;

		Loom(int containerId, Inventory inventory, ContainerLevelAccess bench, BlockPos pos) {
			super(containerId, inventory, bench);
			this.bench = bench;
			this.pos = pos;
		}

		@Override
		public boolean stillValid(Player player) {
			return MultibenchMenu.stillValid(bench, player, Station.LOOM);
		}

		@Override
		public BlockPos multibenchPos() {
			return pos;
		}
	}

	static final class Cartography extends CartographyTableMenu implements MultibenchMenu {
		private final ContainerLevelAccess bench;
		private final BlockPos pos;

		Cartography(int containerId, Inventory inventory, ContainerLevelAccess bench, BlockPos pos) {
			super(containerId, inventory, bench);
			this.bench = bench;
			this.pos = pos;
		}

		@Override
		public boolean stillValid(Player player) {
			return MultibenchMenu.stillValid(bench, player, Station.CARTOGRAPHY);
		}

		@Override
		public BlockPos multibenchPos() {
			return pos;
		}
	}

	static final class Grindstone extends GrindstoneMenu implements MultibenchMenu {
		private final ContainerLevelAccess bench;
		private final BlockPos pos;

		Grindstone(int containerId, Inventory inventory, ContainerLevelAccess bench, BlockPos pos) {
			super(containerId, inventory, bench);
			this.bench = bench;
			this.pos = pos;
		}

		@Override
		public boolean stillValid(Player player) {
			return MultibenchMenu.stillValid(bench, player, Station.GRINDSTONE);
		}

		@Override
		public BlockPos multibenchPos() {
			return pos;
		}
	}

	/**
	 * The vanilla anvil only wears down a placed anvil block. This one wears down the anvil inside
	 * the bench instead, with the same 12% chance per use.
	 */
	static final class Anvil extends AnvilMenu implements MultibenchMenu {
		private final ContainerLevelAccess bench;
		private final BlockPos pos;

		Anvil(int containerId, Inventory inventory, ContainerLevelAccess bench, BlockPos pos) {
			super(containerId, inventory, bench);
			this.bench = bench;
			this.pos = pos;
		}

		@Override
		protected void onTake(Player player, ItemStack carried) {
			super.onTake(player, carried);

			if (player.hasInfiniteMaterials() || player.getRandom().nextFloat() >= 0.12F) {
				return;
			}

			bench.execute((level, benchPos) -> {
				if (level.getBlockEntity(benchPos) instanceof MultibenchBlockEntity multibench && multibench.damageAnvil()) {
					level.levelEvent(ANVIL_DESTROYED_EVENT, benchPos, 0);
				}
			});
		}

		@Override
		public boolean stillValid(Player player) {
			return MultibenchMenu.stillValid(bench, player, Station.ANVIL);
		}

		@Override
		public BlockPos multibenchPos() {
			return pos;
		}
	}

	/** Bookshelves around the Multibench power it, just like around an enchanting table. */
	static final class Enchanting extends EnchantmentMenu implements MultibenchMenu {
		private final ContainerLevelAccess bench;
		private final BlockPos pos;

		Enchanting(int containerId, Inventory inventory, ContainerLevelAccess bench, BlockPos pos) {
			super(containerId, inventory, bench);
			this.bench = bench;
			this.pos = pos;
		}

		@Override
		public boolean stillValid(Player player) {
			return MultibenchMenu.stillValid(bench, player, Station.ENCHANTING);
		}

		@Override
		public BlockPos multibenchPos() {
			return pos;
		}
	}
}
