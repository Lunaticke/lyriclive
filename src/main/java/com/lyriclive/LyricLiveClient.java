package com.lyriclive;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LyricLiveClient implements ClientModInitializer {
	public static final String MOD_ID = "lyriclive";
	public static final Logger LOG = LoggerFactory.getLogger(MOD_ID);

	private static KeyMapping openMenu;

	@Override
	public void onInitializeClient() {
		Config.load();
		Bridge.start();

		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath(MOD_ID, "main"));
		openMenu = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.lyriclive.menu", InputConstants.Type.KEYSYM, InputConstants.KEY_L, category));

		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			while (openMenu.consumeClick()) {
				mc.gui.setScreen(new LyricLiveScreen());
			}
		});

		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
				Identifier.fromNamespaceAndPath(MOD_ID, "lyrics"), LyricHud::extract);
	}
}
