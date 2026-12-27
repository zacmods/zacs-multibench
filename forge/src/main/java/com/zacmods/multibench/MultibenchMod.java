package com.zacmods.multibench;

import java.util.Set;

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
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import com.zacmods.multibench.client.MultibenchClient;

@Mod(MultibenchMod.MOD_ID)
public final class MultibenchMod {
	public static final String MOD_ID = "zacs_multibench";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);
	private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
	private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MOD_ID);
	private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, MOD_ID);

	public static final RegistryObject<MultibenchBlock> BLOCK = BLOCKS.register("multibench",
			() -> new MultibenchBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CRAFTING_TABLE).setId(BLOCKS.key("multibench"))));

	/** useBlockDescriptionPrefix gives the item the block's name, as in the Fabric version. */
	public static final RegistryObject<BlockItem> ITEM = ITEMS.register("multibench",
			() -> new BlockItem(BLOCK.get(), new Item.Properties().setId(ITEMS.key("multibench")).useBlockDescriptionPrefix()));

	// Forge's access transformer makes this vanilla constructor public.
	public static final RegistryObject<BlockEntityType<MultibenchBlockEntity>> BLOCK_ENTITY = BLOCK_ENTITIES.register("multibench",
			() -> new BlockEntityType<>(MultibenchBlockEntity::new, Set.of(BLOCK.get())));

	public static final RegistryObject<MenuType<WorkstationsMenu>> WORKSTATIONS_MENU = MENUS.register("workstations",
			() -> new MenuType<>(WorkstationsMenu::new, FeatureFlags.VANILLA_SET));

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}

	public MultibenchMod(FMLJavaModLoadingContext context) {
		BusGroup modBus = context.getModBusGroup();

		BLOCKS.register(modBus);
		ITEMS.register(modBus);
		BLOCK_ENTITIES.register(modBus);
		MENUS.register(modBus);

		BuildCreativeModeTabContentsEvent.BUS.addListener(MultibenchMod::addToCreativeTab);
		MultibenchNetwork.init();

		// Forge has no separate client entry point; the client code only loads on the client.
		if (FMLEnvironment.dist == Dist.CLIENT) {
			MultibenchClient.init(modBus);
		}

		LOGGER.info("Multibench loaded");
	}

	private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
			event.accept(ITEM.get());
		}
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
		if (target != Station.MANAGE) {
			MultibenchNetwork.sendStationOpened(player, new StationOpenedPayload(target.ordinal(), bench.installedMask()));
		}

		StationProvider provider = new StationProvider(target, bench);

		if (switching) {
			// Forge's version of openMenu closes the old menu on the server only, so the client
			// swaps screens without closing the old one first and the mouse stays where it was.
			// (The vanilla one tells the client to close the screen, which recentres the mouse.)
			player.openMenu(provider, extraData -> {
			});
		} else {
			player.openMenu(provider);
		}
	}

	/**
	 * A player clicked a station tab. Only allowed from a bench screen that is still valid, and only
	 * for a station that bench really holds.
	 */
	static void handleSwitch(ServerPlayer player, int stationId) {
		Station station = Station.byId(stationId);
		AbstractContainerMenu current = player.containerMenu;

		if (station == null || !(current instanceof MultibenchMenu benchMenu) || !current.stillValid(player)) {
			return;
		}

		if (player.level().getBlockEntity(benchMenu.multibenchPos()) instanceof MultibenchBlockEntity bench && bench.has(station)) {
			open(player, bench, station, true);
		}
	}

	private record StationProvider(Station station, MultibenchBlockEntity bench) implements MenuProvider {
		@Override
		public Component getDisplayName() {
			return station.title();
		}

		@Override
		public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
			return StationMenus.create(station, containerId, inventory, bench);
		}
	}
}
