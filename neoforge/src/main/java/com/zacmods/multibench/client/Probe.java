package com.zacmods.multibench.client;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

import com.zacmods.multibench.*;

/** Temporary in-game check. */
@Mod(value = MultibenchMod.MOD_ID, dist = Dist.CLIENT)
public class Probe {
	static final Item[] ALL = {Items.STONECUTTER, Items.SMITHING_TABLE, Items.LOOM, Items.CARTOGRAPHY_TABLE, Items.GRINDSTONE, Items.ANVIL, Items.ENCHANTING_TABLE};
	int ticks;
	int step;
	BlockPos pos;

	static void log(String name, Object value) {
		System.out.println("PROBE " + name + " = " + value);
	}

	static void check(String name, boolean ok) {
		System.out.println("PROBE " + (ok ? "PASS " : "FAIL ") + name);
	}

	interface Job {
		void run(ServerPlayer p, ServerLevel level) throws Exception;
	}

	static void server(Minecraft mc, Job job) {
		mc.getSingleplayerServer().execute(() -> {
			try {
				ServerPlayer p = mc.getSingleplayerServer().getPlayerList().getPlayers().get(0);
				job.run(p, (ServerLevel) p.level());
			} catch (Throwable t) {
				check("exception " + t, false);
				t.printStackTrace(System.out);
			}
		});
	}

	MultibenchBlockEntity bench(ServerLevel level) {
		return (MultibenchBlockEntity) level.getBlockEntity(pos);
	}

	BlockHitResult hit() {
		return new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
	}

	static int full() {
		int m = 0;
		for (Station s : Station.values()) m |= s.bit();
		return m;
	}

	ItemStack takeDrop(ServerLevel level, String what) {
		List<ItemEntity> drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(4));
		ItemStack found = ItemStack.EMPTY;
		log(what + " drops", drops.stream().map(e -> e.getItem().toString()).toList());
		for (ItemEntity e : drops) {
			if (e.getItem().is(MultibenchMod.ITEM.get())) found = e.getItem().copy();
			e.discard();
		}
		check(what + ": exactly one bench dropped, nothing spilled", drops.size() == 1 && !found.isEmpty());
		return found;
	}

	static long inside(ItemStack stack) {
		var c = stack.get(DataComponents.CONTAINER);
		return c == null ? 0 : c.nonEmptyStream().count();
	}

	public Probe(IEventBus bus) {
		NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> {
			Minecraft mc = Minecraft.getInstance();
			if (mc.player == null || mc.level == null || mc.getSingleplayerServer() == null) return;
			if (++ticks < 100 || ticks % 25 != 0) return;
			try {
				tick(mc, step++);
			} catch (Throwable t) {
				check("client exception " + t, false);
				t.printStackTrace(System.out);
				mc.stop();
			}
		});
	}

	void tick(Minecraft mc, int s) {
		int n = Station.values().length;
		if (s == 0) {
			pos = mc.player.blockPosition().offset(2, 0, 0);
			server(mc, (p, level) -> {
				p.setGameMode(GameType.SURVIVAL);
				level.setBlockAndUpdate(pos, MultibenchMod.BLOCK.get().defaultBlockState());
				ItemStack cutter = new ItemStack(Items.STONECUTTER, 2);
				p.setItemInHand(InteractionHand.MAIN_HAND, cutter);
				p.gameMode.useItemOn(p, level, p.getMainHandItem(), InteractionHand.MAIN_HAND, hit());
				check("right-click puts a workstation in", bench(level).has(Station.STONECUTTER) && p.getMainHandItem().getCount() == 1);
				check("no screen opened by installing", p.containerMenu == p.inventoryMenu);
				p.gameMode.useItemOn(p, level, p.getMainHandItem(), InteractionHand.MAIN_HAND, hit());
				check("right-click with a duplicate opens the bench", p.containerMenu instanceof MultibenchMenu);
				check("duplicate not consumed", p.getMainHandItem().getCount() == 1);
				p.closeContainer();
				p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
			});
		} else if (s == 1) {
			server(mc, (p, level) -> MultibenchMod.open(p, bench(level), Station.MANAGE, false));
		} else if (s == 2) {
			shot(mc, "workstations, one installed");
			server(mc, (p, level) -> {
				for (Item i : ALL) bench(level).tryInstall(new ItemStack(i));
				check("all seven installed", bench(level).installedMask() == full());
				MultibenchMod.open(p, bench(level), Station.CRAFTING, false);
			});
		} else if (s < 3 + 2 * n) {
			int i = (s - 3) / 2;
			Station st = Station.values()[i];
			if ((s - 3) % 2 == 0) {
				if (i > 0) PacketDistributor.sendToServer(new SwitchStationPayload(i));
			} else {
				Screen screen = mc.screen;
				log("screen " + st, screen == null ? null : screen.getClass().getSimpleName());
				long tabs = screen == null ? 0 : screen.children().stream().filter(w -> w instanceof StationTabs.Tab t && t.visible).count();
				check("tabs on " + st + " (" + tabs + ")", tabs == n);
				check("menu type " + st, mc.player.containerMenu.getType() == st.menuType());
				shot(mc, st.toString());
			}
		} else if (s == 3 + 2 * n) {
			mc.player.closeContainer();
			server(mc, (p, level) -> {
				BlockPos b = pos;
				CompoundTag tag = bench(level).saveWithFullMetadata(level.registryAccess());
				MultibenchBlockEntity copy = (MultibenchBlockEntity) BlockEntity.loadStatic(b, level.getBlockState(b), tag, level.registryAccess());
				check("save and load keeps everything", copy.installedMask() == full() && copy.lastStation() == bench(level).lastStation());
				log("saved", tag);

				level.destroyBlock(b, true, p);
				ItemStack drop = takeDrop(level, "survival break");
				check("survival break keeps all 7 inside (" + inside(drop) + ")", inside(drop) == 7);
				List<String> tip = drop.getTooltipLines(Item.TooltipContext.of(level), p, TooltipFlag.NORMAL).stream().map(c -> c.getString()).toList();
				log("tooltip", tip);
				check("tooltip lists contents", tip.size() > 5);

				p.setItemInHand(InteractionHand.MAIN_HAND, drop);
				BlockPos floor = b.below();
				if (level.getBlockState(floor).isAir()) level.setBlockAndUpdate(floor, Blocks.STONE.defaultBlockState());
				MultibenchMod.ITEM.get().place(new BlockPlaceContext(p, InteractionHand.MAIN_HAND, drop, new BlockHitResult(Vec3.atCenterOf(floor), Direction.UP, floor, false)));
				check("re-placed bench has everything", level.getBlockEntity(b) instanceof MultibenchBlockEntity m && m.installedMask() == full());

				p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
				p.setGameMode(GameType.CREATIVE);
				p.gameMode.destroyBlock(b);
				ItemStack creative = takeDrop(level, "creative break");
				check("creative break keeps all 7 inside (" + inside(creative) + ")", inside(creative) == 7);

				level.setBlockAndUpdate(b, MultibenchMod.BLOCK.get().defaultBlockState());
				bench(level).tryInstall(new ItemStack(Items.ANVIL));
				boolean b1 = bench(level).damageAnvil(), b2 = bench(level).damageAnvil(), b3 = bench(level).damageAnvil();
				check("anvil wears out on the third hit", !b1 && !b2 && b3 && !bench(level).has(Station.ANVIL));

				var src = mc.getSingleplayerServer().createCommandSourceStack().withEntity(p);
				mc.getSingleplayerServer().getCommands().performPrefixedCommand(src, "recipe take " + p.getScoreboardName() + " *");
				mc.getSingleplayerServer().getCommands().performPrefixedCommand(src, "recipe give " + p.getScoreboardName() + " zacs_multibench:multibench");
				mc.getSingleplayerServer().getCommands().performPrefixedCommand(src, "advancement test " + p.getScoreboardName() + " zacs_multibench:recipes/decorations/multibench");
				check("recipe loaded and unlockable", p.getRecipeBook().contains(MultibenchMod.id("multibench")));
				p.getInventory().add(new ItemStack(MultibenchMod.ITEM.get()));
				p.getInventory().add(drop.isEmpty() ? creative : drop);
			});
		} else if (s == 5 + 2 * n) {
			mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player));
		} else if (s == 6 + 2 * n) {
			shot(mc, "inventory (item model)");
		} else if (s == 7 + 2 * n) {
			mc.setScreen(null);
			mc.player.setYRot(-90F);
			mc.player.setXRot(35F);
		} else if (s == 8 + 2 * n) {
			shot(mc, "bench in the world");
		} else if (s == 9 + 2 * n) {
			log("DONE", true);
			mc.stop();
		}
	}

	void shot(Minecraft mc, String what) {
		log("shot", what);
		Screenshot.grab(mc.gameDirectory, mc.getMainRenderTarget(), c -> log("saved shot " + what, c.getString()));
	}
}
