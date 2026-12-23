package com.zacmods.multibench;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * Server to client, sent just before a station's screen opens: the screen that follows belongs to a
 * Multibench showing {@code station}, and {@code mask} says which station tabs to show.
 */
public record StationOpenedPayload(int station, int mask) {
	public static final StreamCodec<RegistryFriendlyByteBuf, StationOpenedPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, StationOpenedPayload::station,
			ByteBufCodecs.VAR_INT, StationOpenedPayload::mask,
			StationOpenedPayload::new
	);
}
