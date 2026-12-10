package com.zacmods.multibench.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

/** Reads where a container screen's window sits, so the station tabs can sit on top of it (and follow it when the recipe book opens). */
@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {
	@Accessor("leftPos")
	int zacsMultibench$getLeftPos();

	@Accessor("topPos")
	int zacsMultibench$getTopPos();
}
