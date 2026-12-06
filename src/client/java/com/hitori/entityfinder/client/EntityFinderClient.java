
package com.hitori.entityfinder.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.util.Identifier;

public class EntityFinderClient implements ClientModInitializer {

	private static final Identifier CIRCLE =
			Identifier.of("entityfinder", "textures/gui/circle.png");

	@Override
	public void onInitializeClient() {

		/// Register config
		EntityFinderConfig.load();

		// Register keybind
		EntityFinderKeybind.register();

		// Player Distance HUD
		HudElementRegistry.addLast(
				Identifier.of("entityfinder", "player_distance"),
				(context, tickCounter) ->
						PlayerDistanceHud.render(context)
		);

		// Entity Finder status indicator
		HudElementRegistry.addLast(
				Identifier.of("entityfinder", "status_indicator"),
				(context, tickCounter) ->
						renderStatus(context)
		);

		// Client tick events
		ClientTickEvents.END_CLIENT_TICK.register(client -> {

			EntityGlowManager.update();

			// Open / close GUI with R
			while (EntityFinderKeybind.OPEN_GUI.wasPressed()) {

				if (client.currentScreen == null) {
					client.setScreen(new EntityFinderScreen());

				} else if (client.currentScreen instanceof EntityFinderScreen) {
					client.setScreen(null);
				}
			}

			// Toggle Entity Finder with H
			while (EntityFinderKeybind.TOGGLE_FINDER.wasPressed()) {

				EntityGlowManager.toggle();

				System.out.println(
						"[Entity Finder] "
								+ (EntityGlowManager.isEnabled() ? "ON" : "OFF")
				);
			}
		});

		System.out.println("[Entity Finder] Client initialized!");
	}

	private static void renderStatus(DrawContext context) {

		if (!EntityGlowManager.isEnabled()) {
			return;
		}

		MinecraftClient client = MinecraftClient.getInstance();

		int x = 5;
		int y = context.getScaledWindowHeight() - 18;

		// Draw circular indicator using PNG texture
		context.drawTexture(
				RenderPipelines.GUI_TEXTURED,
				CIRCLE,
				x,
				y,
				0f,
				0f,
				5,
				5,
				5,
				5,
				0xFF55DD77
		);

		// Draw status text
		context.drawText(
				client.textRenderer,
				"Entity Finder Active",
				x + 10,
				y - 1,
				0xFF55DD77,
				true
		);
	}
}
