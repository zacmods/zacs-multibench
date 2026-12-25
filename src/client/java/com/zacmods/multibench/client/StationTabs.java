package com.zacmods.multibench.client;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntSupplier;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import com.zacmods.multibench.Station;
import com.zacmods.multibench.SwitchStationPayload;
import com.zacmods.multibench.client.mixin.AbstractContainerScreenAccessor;

/**
 * The row of tabs along the top of a Multibench screen: one per station the bench holds, plus the
 * Workstations page at the end. Clicking a tab asks the server to switch; the server checks it.
 */
public final class StationTabs {
	public static final int SIZE = 20;
	public static final int SPACING = 22;

	private static final ResourceLocation TAB = ResourceLocation.withDefaultNamespace("widget/button");
	private static final ResourceLocation TAB_HOVERED = ResourceLocation.withDefaultNamespace("widget/button_highlighted");
	private static final ResourceLocation TAB_CURRENT = ResourceLocation.withDefaultNamespace("widget/button_disabled");

	private final AbstractContainerScreen<?> screen;
	private final Station current;
	private final IntSupplier mask;
	private final List<Tab> tabs = new ArrayList<>();

	public StationTabs(AbstractContainerScreen<?> screen, Station current, IntSupplier mask) {
		this.screen = screen;
		this.current = current;
		this.mask = mask;

		for (Station station : Station.values()) {
			tabs.add(new Tab(station));
		}

		refresh();
	}

	public List<Tab> widgets() {
		return tabs;
	}

	/** Shows the tabs for the stations the bench holds right now and lines them up. */
	public void refresh() {
		int installed = mask.getAsInt();
		int column = 0;

		for (Tab tab : tabs) {
			tab.visible = tab.station.isIn(installed);

			if (tab.visible) {
				tab.column = column++;
			}

			tab.place();
		}
	}

	public final class Tab extends Button {
		private final Station station;
		private final ItemStack icon;
		private int column;

		Tab(Station station) {
			super(0, 0, SIZE, SIZE, station == Station.MANAGE ? station.title() : station.icon().getHoverName(), button -> select(station), Button.DEFAULT_NARRATION);
			this.station = station;
			this.icon = station.icon();
			this.active = station != current;
		}

		/** Sits just above the screen's window, following it when the recipe book moves it. */
		void place() {
			AbstractContainerScreenAccessor window = (AbstractContainerScreenAccessor) screen;
			setPosition(window.zacsMultibench$getLeftPos() + column * SPACING, window.zacsMultibench$getTopPos() - SIZE - 2);
		}

		@Override
		protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
			place();

			ResourceLocation sprite = !active ? TAB_CURRENT : isHovered() ? TAB_HOVERED : TAB;
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, getX(), getY(), width, height);
			graphics.renderItem(icon, getX() + 2, getY() + 2);

			if (isHovered()) {
				graphics.setTooltipForNextFrame(Minecraft.getInstance().font, getMessage(), mouseX, mouseY);
			}
		}
	}

	private void select(Station station) {
		if (station != current) {
			ClientPlayNetworking.send(new SwitchStationPayload(station.ordinal()));
		}
	}
}
