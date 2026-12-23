package com.zacmods.multibench.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * Minecraft 26.1 to 26.3 version. Adapts this version's button drawing method (which takes the
 * mouse position as arguments) to the version-neutral {@link #draw} that {@link StationTabs} uses.
 */
abstract class TabButtonBase extends Button {
	protected TabButtonBase(int x, int y, int width, int height, Component message, OnPress onPress) {
		super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
	}

	protected abstract void draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY);

	@Override
	protected final void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		draw(graphics, mouseX, mouseY);
	}

	protected static void blitSprite(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height) {
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, width, height);
	}
}
