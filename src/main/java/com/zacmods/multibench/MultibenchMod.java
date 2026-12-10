package com.zacmods.multibench;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;

public class MultibenchMod implements ModInitializer {
	public static final String MOD_ID = "zacs_multibench";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final ResourceKey<Block> BLOCK_KEY = ResourceKey.create(Registries.BLOCK, id("multibench"));
	public static final Block BLOCK = Registry.register(
			BuiltInRegistries.BLOCK,
			BLOCK_KEY,
			new MultibenchBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CRAFTING_TABLE).setId(BLOCK_KEY))
	);

	public static final ResourceKey<Item> ITEM_KEY = ResourceKey.create(Registries.ITEM, id("multibench"));
	public static final Item ITEM = Registry.register(
			BuiltInRegistries.ITEM,
			ITEM_KEY,
			new BlockItem(BLOCK, new Item.Properties().setId(ITEM_KEY).useBlockDescriptionPrefix())
	);

	public static final BlockEntityType<MultibenchBlockEntity> BLOCK_ENTITY = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE,
			id("multibench"),
			FabricBlockEntityTypeBuilder.create(MultibenchBlockEntity::new, BLOCK).build()
	);

	public static final MenuType<WorkstationsMenu> WORKSTATIONS_MENU = Registry.register(
			BuiltInRegistries.MENU,
			id("workstations"),
			new MenuType<>(WorkstationsMenu::new, FeatureFlags.VANILLA_SET)
	);

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(output -> output.accept(ITEM));

		PayloadTypeRegistry.serverboundPlay().register(SwitchStationPayload.TYPE, SwitchStationPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(StationOpenedPayload.TYPE, StationOpenedPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(SwitchStationPayload.TYPE,
				(payload, context) -> handleSwitch(context.player(), payload.station()));

		LOGGER.info("Multibench loaded");
	}

	/**
	 * Opens {@code station} at {@code bench} for the player. Falls back to crafting if the station
	 * isn't in the bench. {@code switching} means the player clicked a tab in an open bench screen:
	 * the new screen replaces the old one without moving the mouse back to the middle.
	 */
	public static void open(ServerPlayer player, MultibenchBlockEntity bench, Station station, boolean switching) {
		Station target = bench.has(station) ? station : Station.CRAFTING;
		bench.setLastStation(target);

		// Tell the client which bench screen is coming, so it can add the station tabs to the
		// vanilla screen. The Workstations screen is the mod's own and draws its tabs itself.
		if (target != Station.MANAGE && ServerPlayNetworking.canSend(player, StationOpenedPayload.TYPE)) {
			ServerPlayNetworking.send(player, new StationOpenedPayload(target.ordinal(), bench.installedMask()));
		}

		player.openMenu(new StationProvider(target, bench, switching));
	}

	/**
	 * A player clicked a station tab. Only allowed from a bench screen that is still valid, and only
	 * for a station that bench really holds.
	 */
	private static void handleSwitch(ServerPlayer player, int stationId) {
		Station station = Station.byId(stationId);
		AbstractContainerMenu current = player.containerMenu;

		if (station == null || !(current instanceof MultibenchMenu benchMenu) || !current.stillValid(player)) {
			return;
		}

		if (player.level().getBlockEntity(benchMenu.multibenchPos()) instanceof MultibenchBlockEntity bench && bench.has(station)) {
			open(player, bench, station, true);
		}
	}

	private record StationProvider(Station station, MultibenchBlockEntity bench, boolean switching) implements MenuProvider {
		@Override
		public Component getDisplayName() {
			return station.title();
		}

		@Override
		public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
			return StationMenus.create(station, containerId, inventory, bench);
		}

		@Override
		public boolean shouldCloseCurrentScreen() {
			return !switching;
		}
	}
}
