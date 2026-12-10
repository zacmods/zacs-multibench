package com.zacmods.multibench.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import com.zacmods.multibench.MultibenchMod;
import com.zacmods.multibench.Station;
import com.zacmods.multibench.WorkstationsMenu;

/**
 * The Workstations page. Each slot shows a faded picture of the workstation it takes; put the
 * block in to add that station's tab, take it out to remove it.
 */
public class WorkstationsScreen extends AbstractContainerScreen<WorkstationsMenu> {
	private static final Identifier TEXTURE = MultibenchMod.id("textures/gui/container/workstations.png");
	private static final int GHOST_TINT = 0xA08B8B8B;

	private StationTabs tabs;

	public WorkstationsScreen(WorkstationsMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, 176, 166);
		inventoryLabelY = imageHeight - 94;
	}

	@Override
	protected void init() {
		super.init();
		tabs = new StationTabs(this, Station.MANAGE, menu::installedMask);
		tabs.widgets().forEach(this::addRenderableWidget);
	}

	@Override
	protected void containerTick() {
		super.containerTick();

		if (tabs != null) {
			tabs.refresh();
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);

		Component hint = Component.translatable("gui.zacs_multibench.hint");
		graphics.text(font, hint, leftPos + (imageWidth - font.width(hint)) / 2, topPos + 58, 0xFF6F6F6F, false);

		SlotWidget hoveredWidget = getHoveredSlot();
		Slot hovered = hoveredWidget != null ? hoveredWidget.slot() : null;

		if (hovered instanceof WorkstationsMenu.StationSlot stationSlot && !hovered.hasItem() && menu.getCarried().isEmpty()) {
			Component tip = Component.translatable("gui.zacs_multibench.empty_slot", stationSlot.station().icon().getHoverName())
					.withStyle(ChatFormatting.GRAY);
			graphics.setTooltipForNextFrame(font, tip, graphics.mouseX(), graphics.mouseY());
		}
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		graphics.blit(GuiPipeline.TEXTURED, TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);

		// Faded picture of the workstation that belongs in each empty slot.
		for (Slot slot : menu.slots) {
			if (slot instanceof WorkstationsMenu.StationSlot stationSlot && !slot.hasItem()) {
				int x = leftPos + slot.x;
				int y = topPos + slot.y;
				graphics.item(stationSlot.station().icon(), x, y);
				graphics.fill(x, y, x + 16, y + 16, GHOST_TINT);
			}
		}
	}
}
