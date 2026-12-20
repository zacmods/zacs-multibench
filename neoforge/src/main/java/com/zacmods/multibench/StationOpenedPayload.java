package com.zacmods.multibench;

import io.netty.buffer.ByteBuf;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server to client, sent just before a station's screen opens: the screen that follows belongs to a
 * Multibench showing {@code station}, and {@code mask} says which station tabs to show.
 */
public record StationOpenedPayload(int station, int mask) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<StationOpenedPayload> TYPE = new CustomPacketPayload.Type<>(MultibenchMod.id("station_opened"));
	public static final StreamCodec<ByteBuf, StationOpenedPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, StationOpenedPayload::station,
			ByteBufCodecs.VAR_INT, StationOpenedPayload::mask,
			StationOpenedPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
