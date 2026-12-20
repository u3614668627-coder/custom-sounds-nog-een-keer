package com.soundswap.client.gui;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** Kleine hulpjes voor de schermen. */
final class Ui {
	static final float[] VOLUMES = {0.1f, 0.2f, 0.3f, 0.4f, 0.5f, 0.6f, 0.7f, 0.8f, 0.9f, 1.0f, 1.5f, 2.0f};
	static final int WHITE = 0xFFFFFFFF;
	static final int GRAY = 0xFFAAAAAA;
	static final int RED = 0xFFFF5555;
	static final int GREEN = 0xFF55FF55;

	static float nextVolume(float current) {
		for (float v : VOLUMES) {
			if (v > current + 0.001f) return v;
		}
		return VOLUMES[0];
	}

	static String pct(float v) {
		return Math.round(v * 100) + "%";
	}

	static Button button(Component label, Button.OnPress press, int x, int y, int w, int h) {
		return Button.builder(label, press).pos(x, y).size(w, h).build();
	}

	static Button button(String label, Button.OnPress press, int x, int y, int w, int h) {
		return button(Component.literal(label), press, x, y, w, h);
	}

	static Component onOff(String label, boolean on) {
		return Component.literal(label + ": " + (on ? "AAN" : "UIT")).withStyle(on ? ChatFormatting.GREEN : ChatFormatting.RED);
	}

	private Ui() {
	}
}
