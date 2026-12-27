package com.zacmods.multibench;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** Client to server: "switch the Multibench I have open to this station" (a {@link Station} ordinal). */
public record SwitchStationPayload(int station) {
	public static final StreamCodec<RegistryFriendlyByteBuf, SwitchStationPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, SwitchStationPayload::station,
			SwitchStationPayload::new
	);
}
