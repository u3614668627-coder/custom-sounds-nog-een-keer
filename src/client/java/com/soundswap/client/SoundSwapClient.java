package com.soundswap.client;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionResult;

import com.soundswap.SoundSwap;
import com.soundswap.client.gui.SwapScreen;

public class SoundSwapClient implements ClientModInitializer {
	public static KeyMapping openKey;

	@Override
	public void onInitializeClient() {
		SwapConfig.load();
		SoundLibrary.ensureDefaults();

		KeyMapping.Category category = KeyMapping.Category.register(SoundSwap.id("main"));
		openKey = KeyBindingHelper.registerKeyBinding(
				new KeyMapping("key.soundswap.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, category));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (openKey.consumeClick()) {
				client.setScreen(new SwapScreen(null));
			}
			MusicPlayer.tick(client);
		});

		// Onthoudt wie jij slaat, zodat een dood binnen 5 seconden als jouw kill telt.
		AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
			if (world.isClientSide() && player == Minecraft.getInstance().player) {
				EventHandler.onAttack(entity);
			}
			return InteractionResult.PASS;
		});

		// Kills met pijlen, crystals, enz. herkennen we aan het doodsbericht.
		ClientReceiveMessageEvents.GAME.register(EventHandler::onGameMessage);

		SoundSwap.LOGGER.info("Sound Swap geladen. Druk op K om het menu te openen.");
	}
}
