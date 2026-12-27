package com.zacmods.multibench;

import java.util.function.Consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(MultibenchMod.MOD_ID)
public class MultibenchMod {
	public static final String MOD_ID = "zacs_multibench";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MOD_ID);
	private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
	private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MOD_ID);
	private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, MOD_ID);

	public static final DeferredBlock<MultibenchBlock> BLOCK = BLOCKS.registerBlock(
			"multibench",
			MultibenchBlock::new,
			BlockBehaviour.Properties.ofFullCopy(Blocks.CRAFTING_TABLE)
	);

	/**
	 * registerBlock and registerSimpleBlockItem give the block and item their ids, and the item the
	 * block's name, like the Fabric version's setId and useBlockDescriptionPrefix.
	 */
	public static final DeferredItem<BlockItem> ITEM = ITEMS.registerSimpleBlockItem(BLOCK);

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MultibenchBlockEntity>> BLOCK_ENTITY = BLOCK_ENTITIES.register(
			"multibench",
			() -> new BlockEntityType<>(MultibenchBlockEntity::new, BLOCK.get())
	);

	public static final DeferredHolder<MenuType<?>, MenuType<WorkstationsMenu>> WORKSTATIONS_MENU = MENUS.register(
			"workstations",
			() -> new MenuType<>(WorkstationsMenu::new, FeatureFlags.VANILLA_SET)
	);

	/** Set by the client code. Does nothing on a dedicated server, which never receives this message. */
	private static Consumer<StationOpenedPayload> stationOpenedHandler = payload -> {
	};

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}

	public MultibenchMod(IEventBus modBus) {
		BLOCKS.register(modBus);
		ITEMS.register(modBus);
		BLOCK_ENTITIES.register(modBus);
		MENUS.register(modBus);

		modBus.addListener(MultibenchMod::addToCreativeTab);
		modBus.addListener(MultibenchMod::registerPayloads);

		LOGGER.info("Multibench loaded");
	}

	private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
			event.accept(ITEM);
		}
	}

	/**
	 * Both payloads run on the main game thread (NeoForge's default). What the client does with
	 * {@link StationOpenedPayload} is set from client code, in MultibenchClient.
	 */
	private static void registerPayloads(RegisterPayloadHandlersEvent event) {
		PayloadRegistrar registrar = event.registrar("1");
		registrar.playToServer(SwitchStationPayload.TYPE, SwitchStationPayload.CODEC,
				(payload, context) -> {
					if (context.player() instanceof ServerPlayer player) {
						handleSwitch(player, payload.station());
					}
				});
		registrar.playToClient(StationOpenedPayload.TYPE, StationOpenedPayload.CODEC,
				(payload, context) -> stationOpenedHandler.accept(payload));
	}

	public static void setStationOpenedHandler(Consumer<StationOpenedPayload> handler) {
		stationOpenedHandler = handler;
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
		if (target != Station.MANAGE && player.connection.hasChannel(StationOpenedPayload.TYPE)) {
			PacketDistributor.sendToPlayer(player, new StationOpenedPayload(target.ordinal(), bench.installedMask()));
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
		public boolean shouldTriggerClientSideContainerClosingOnOpen() {
			return !switching;
		}
	}
}
