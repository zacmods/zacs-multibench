package com.zacmods.multibench.client;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

/**
 * Minecraft 26.4 version. Adapts this version's container-screen methods (which read the mouse
 * position from the graphics object) to the version-neutral hooks that {@link WorkstationsScreen} uses.
 */
abstract class BenchScreenBase<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> {
	/** The window is 176 x 166. */
	protected BenchScreenBase(T menu, Inventory inventory, Component title) {
		super(menu, inventory, title, 176, 166);
	}

	/** Drawn on top of everything else, after the slots and items. */
	protected abstract void extractForeground(GuiGraphicsExtractor graphics, int mouseX, int mouseY);

	/** Drawn as the window's background, under the slots. */
	protected abstract void extractWindow(GuiGraphicsExtractor graphics);

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		extractForeground(graphics, graphics.mouseX(), graphics.mouseY());
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		extractWindow(graphics);
	}

	protected @Nullable Slot hoveredSlot() {
		SlotWidget widget = getHoveredSlot();
		return widget != null ? widget.slot() : null;
	}

	/** Draws {@code width} x {@code height} pixels from the top left of a 256 x 256 texture. */
	protected static void blitTexture(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, int width, int height) {
		graphics.blit(GuiPipeline.TEXTURED, texture, x, y, 0, 0, width, height, 256, 256);
	}
}
