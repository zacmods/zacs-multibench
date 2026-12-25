package com.zacmods.multibench;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

/** Temporary check: does a bench broken in survival keep its workstations? */
public class BreakProbe implements ModInitializer {
	private int ticks;

	@Override
	public void onInitialize() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			ServerLevel level = server.overworld();
			ticks++;
			if (ticks == 1) level.setChunkForced(0, 0, true);
			if (ticks != 100) return;
			try {
				run(level);
			} catch (Throwable t) {
				System.out.println("PROBE EXCEPTION " + t);
				t.printStackTrace(System.out);
			}
			System.out.println("PROBE DONE");
			server.halt(false);
		});
	}

	private static void run(ServerLevel level) {
		BlockPos pos = new BlockPos(8, 200, 8);
		BlockPos floor = pos.below();
		level.setBlockAndUpdate(floor, Blocks.STONE.defaultBlockState());
		level.setBlockAndUpdate(pos, MultibenchMod.BLOCK.defaultBlockState());
		MultibenchBlockEntity bench = (MultibenchBlockEntity) level.getBlockEntity(pos);
		for (Item i : new Item[] {Items.STONECUTTER, Items.SMITHING_TABLE, Items.LOOM, Items.CARTOGRAPHY_TABLE, Items.GRINDSTONE, Items.ANVIL, Items.ENCHANTING_TABLE}) {
			bench.tryInstall(new ItemStack(i));
		}
		int before = Integer.bitCount(bench.installedMask()) - 2;

		FakePlayer player = FakePlayer.get(level);
		player.setPos(8.5, 200, 6.5);
		player.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
		player.gameMode.destroyBlock(pos);

		List<ItemEntity> drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(4));
		System.out.println("PROBE installed before breaking: " + before + ", items dropped: " + drops.stream().map(e -> e.getItem().toString()).toList());
		ItemStack drop = ItemStack.EMPTY;
		for (ItemEntity e : drops) {
			if (e.getItem().is(MultibenchMod.ITEM)) drop = e.getItem().copy();
			e.discard();
		}
		System.out.println("PROBE container on the drop: " + drop.get(DataComponents.CONTAINER));

		player.setItemInHand(InteractionHand.MAIN_HAND, drop);
		((BlockItem) MultibenchMod.ITEM).place(new BlockPlaceContext(player, InteractionHand.MAIN_HAND, drop, new BlockHitResult(Vec3.atCenterOf(floor), Direction.UP, floor, false)));
		int after = level.getBlockEntity(pos) instanceof MultibenchBlockEntity m ? Integer.bitCount(m.installedMask()) - 2 : -1;
		System.out.println("PROBE RESULT workstations after breaking and re-placing: " + after + " of 7");
		level.removeBlock(pos, false);
	}
}
