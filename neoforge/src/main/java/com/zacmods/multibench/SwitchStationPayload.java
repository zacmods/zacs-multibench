package com.zacmods.multibench;

import io.netty.buffer.ByteBuf;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: "switch the Multibench I have open to this station" (a {@link Station} ordinal). */
public record SwitchStationPayload(int station) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<SwitchStationPayload> TYPE = new CustomPacketPayload.Type<>(MultibenchMod.id("switch_station"));
	public static final StreamCodec<ByteBuf, SwitchStationPayload> CODEC = ByteBufCodecs.VAR_INT.map(SwitchStationPayload::new, SwitchStationPayload::station);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
