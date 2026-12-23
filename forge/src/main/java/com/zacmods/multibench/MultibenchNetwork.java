package com.zacmods.multibench;

import java.util.function.Consumer;

import net.minecraft.server.level.ServerPlayer;

import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

/**
 * The mod's network channel, with its two messages. Both are handled on the main game thread.
 *
 * <p>Forge only lets a player join when both sides have the channel (with the same protocol
 * version), so the mod has to be installed on the server and every client.
 */
public final class MultibenchNetwork {
	private static final int PROTOCOL_VERSION = 1;

	/** Set by the client code. Does nothing on a dedicated server, which never receives this message. */
	private static Consumer<StationOpenedPayload> stationOpenedHandler = payload -> {
	};

	private static final SimpleChannel CHANNEL = ChannelBuilder.named(MultibenchMod.id("main"))
			.networkProtocolVersion(PROTOCOL_VERSION)
			.simpleChannel()
			.messageBuilder(SwitchStationPayload.class, NetworkDirection.PLAY_TO_SERVER)
			.codec(SwitchStationPayload.CODEC)
			.consumerMainThread((payload, context) -> {
				ServerPlayer player = context.getSender();

				if (player != null) {
					MultibenchMod.handleSwitch(player, payload.station());
				}
			})
			.add()
			.messageBuilder(StationOpenedPayload.class, NetworkDirection.PLAY_TO_CLIENT)
			.codec(StationOpenedPayload.CODEC)
			.consumerMainThread((payload, context) -> stationOpenedHandler.accept(payload))
			.add()
			.build();

	private MultibenchNetwork() {
	}

	/** Builds the channel. Forge wants channels made while mods are being constructed. */
	static void init() {
	}

	public static void setStationOpenedHandler(Consumer<StationOpenedPayload> handler) {
		stationOpenedHandler = handler;
	}

	static void sendStationOpened(ServerPlayer player, StationOpenedPayload payload) {
		if (CHANNEL.isRemotePresent(player.connection.getConnection())) {
			CHANNEL.send(payload, PacketDistributor.PLAYER.with(player));
		}
	}

	public static void sendSwitchStation(SwitchStationPayload payload) {
		CHANNEL.send(payload, PacketDistributor.SERVER.noArg());
	}
}
