package com.zacmods.multibench;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;

/** Marks a menu opened from a Multibench, so the server knows where the player's bench is when they switch tabs. */
public interface MultibenchMenu {
	BlockPos multibenchPos();

	/** The bench is still there, still has this station, and the player is close enough. */
	static boolean stillValid(ContainerLevelAccess access, Player player, Station station) {
		return access.evaluate((level, pos) -> level.getBlockEntity(pos) instanceof MultibenchBlockEntity bench
				&& bench.has(station)
				&& player.isWithinBlockInteractionRange(pos, 4.0), true);
	}
}
