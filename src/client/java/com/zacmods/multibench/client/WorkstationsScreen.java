package com.zacmods.multibench.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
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
	private static final ResourceLocation TEXTURE = MultibenchMod.id("textures/gui/container/workstations.png");
	private static final int GHOST_TINT = 0xA08B8B8B;

	private StationTabs tabs;

	public WorkstationsScreen(WorkstationsMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title);
		imageWidth = 176;
		imageHeight = 166;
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
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.render(graphics, mouseX, mouseY, partialTick);

		Component hint = Component.translatable("gui.zacs_multibench.hint");
		graphics.drawString(font, hint, leftPos + (imageWidth - font.width(hint)) / 2, topPos + 58, 0xFF6F6F6F, false);

		Slot hovered = hoveredSlot;

		if (hovered instanceof WorkstationsMenu.StationSlot stationSlot && !hovered.hasItem() && menu.getCarried().isEmpty()) {
			Component tip = Component.translatable("gui.zacs_multibench.empty_slot", stationSlot.station().icon().getHoverName())
					.withStyle(ChatFormatting.GRAY);
			graphics.renderTooltip(font, tip, mouseX, mouseY);
		}

		renderTooltip(graphics, mouseX, mouseY);
	}

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
		graphics.blit(RenderType::guiTextured, TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);

		// Faded picture of the workstation that belongs in each empty slot.
		for (Slot slot : menu.slots) {
			if (slot instanceof WorkstationsMenu.StationSlot stationSlot && !slot.hasItem()) {
				int x = leftPos + slot.x;
				int y = topPos + slot.y;
				graphics.renderItem(stationSlot.station().icon(), x, y);
				// Items are drawn in front of plain fills, so this uses the recipe book's ghost overlay.
				graphics.fill(RenderType.guiGhostRecipeOverlay(), x, y, x + 16, y + 16, GHOST_TINT);
			}
		}
	}
}
