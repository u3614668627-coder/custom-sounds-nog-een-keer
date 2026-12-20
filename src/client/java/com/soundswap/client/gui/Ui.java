package com.soundswap.client.gui;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** Shared style and helpers for the screens. */
final class Ui {
	static final float[] VOLUMES = {0.1f, 0.2f, 0.3f, 0.4f, 0.5f, 0.6f, 0.7f, 0.8f, 0.9f, 1.0f, 1.5f, 2.0f};

	static final int WHITE = 0xFFFFFFFF;
	static final int GRAY = 0xFFA8A8B8;
	static final int DIM = 0xFF6C6C7C;
	static final int RED = 0xFFFF6B6B;
	static final int GREEN = 0xFF6BFF8A;
	static final int YELLOW = 0xFFFFD866;

	private static final int BG = 0xE0111118;
	private static final int BORDER = 0xFF383852;
	private static final int ACCENT = 0xFF4DA3FF;
	private static final int STRIPE = 0x16FFFFFF;

	/** The window everything is drawn in: position and width of the panel and its content. */
	record Frame(int px, int py, int pw, int ph, int ix, int iw) {
		int bottom() {
			return py + ph;
		}
	}

	static Frame frame(int screenW, int screenH) {
		int pw = Math.min(screenW - 12, 420);
		int px = (screenW - pw) / 2;
		return new Frame(px, 6, pw, screenH - 12, px + 12, pw - 24);
	}

	static void panel(GuiGraphics g, Frame f) {
		g.fill(f.px(), f.py(), f.px() + f.pw(), f.py() + f.ph(), BG);
		g.fill(f.px(), f.py(), f.px() + f.pw(), f.py() + 1, BORDER);
		g.fill(f.px(), f.bottom() - 1, f.px() + f.pw(), f.bottom(), BORDER);
		g.fill(f.px(), f.py(), f.px() + 1, f.bottom(), BORDER);
		g.fill(f.px() + f.pw() - 1, f.py(), f.px() + f.pw(), f.bottom(), BORDER);
	}

	/** Title + subtitle at the top of the panel, with a colored line below. */
	static void header(GuiGraphics g, Font font, Frame f, String title, String subtitle, int subtitleColor) {
		int cx = f.px() + f.pw() / 2;
		g.drawCenteredString(font, title, cx, f.py() + 8, WHITE);
		g.drawCenteredString(font, fit(font, subtitle, f.pw() - 20), cx, f.py() + 20, subtitleColor);
		g.fill(f.px() + 1, f.py() + 32, f.px() + f.pw() - 1, f.py() + 34, ACCENT);
	}

	static void stripe(GuiGraphics g, Frame f, int y, int h) {
		g.fill(f.ix() - 4, y, f.ix() + f.iw() + 4, y + h, STRIPE);
	}

	static void underline(GuiGraphics g, int x, int y, int w) {
		g.fill(x, y, x + w, y + 2, ACCENT);
	}

	/** Shortens a text with "..." if it does not fit the width. */
	static String fit(Font font, String s, int maxWidth) {
		if (font.width(s) <= maxWidth) return s;
		int dots = font.width("...");
		StringBuilder sb = new StringBuilder();
		for (char c : s.toCharArray()) {
			if (font.width(sb.toString() + c) + dots > maxWidth) break;
			sb.append(c);
		}
		return sb + "...";
	}

	static String stripExt(String name) {
		int dot = name.lastIndexOf('.');
		return dot > 0 ? name.substring(0, dot) : name;
	}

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
		return Component.literal(label + " " + (on ? "ON" : "OFF")).withStyle(on ? ChatFormatting.GREEN : ChatFormatting.RED);
	}

	static Component toggle(boolean on) {
		return Component.literal(on ? "ON" : "OFF").withStyle(on ? ChatFormatting.GREEN : ChatFormatting.RED);
	}

	private Ui() {
	}
}
