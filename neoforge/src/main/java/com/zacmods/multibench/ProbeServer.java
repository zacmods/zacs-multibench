package com.zacmods.multibench;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Temporary: makes a world, then stops the server. */
@Mod(value = MultibenchMod.MOD_ID, dist = Dist.DEDICATED_SERVER)
public class ProbeServer {
	private int ticks;

	public ProbeServer(IEventBus bus) {
		NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post event) -> {
			if (++ticks == 60) event.getServer().halt(false);
		});
	}
}
