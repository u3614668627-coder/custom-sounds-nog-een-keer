package com.soundswap.client.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import com.soundswap.client.EventType;
import com.soundswap.client.SoundLibrary;
import com.soundswap.client.SoundPlayer;
import com.soundswap.client.SwapConfig;

/** Hoofdscherm: per gebeurtenis aan/uit, geluid kiezen, volume en testen. */
public final class SwapScreen extends Screen {
	private final Screen parent;

	public SwapScreen(Screen parent) {
		super(Component.literal("Sound Swap"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		SwapConfig cfg = SwapConfig.get();
		int rowW = Math.min(this.width - 20, 400);
		int x0 = (this.width - rowW) / 2;
		int gap = 2;
		int wTest = 20;
		int wVol = 44;
		int rest = rowW - wTest - wVol - 3 * gap;
		int w1 = rest * 2 / 5;
		int w2 = rest - w1;

		int y = 40;
		for (EventType type : EventType.values()) {
			SwapConfig.EventSetting s = cfg.event(type);
			int x = x0;
			this.addRenderableWidget(Ui.button(nameLabel(type, s), b -> {
				s.enabled = !s.enabled;
				SwapConfig.save();
				b.setMessage(nameLabel(type, s));
			}, x, y, w1, 20));
			x += w1 + gap;
			this.addRenderableWidget(Ui.button(soundLabel(type, s), b -> {
				cycleSound(s);
				SwapConfig.save();
				b.setMessage(soundLabel(type, s));
			}, x, y, w2, 20));
			x += w2 + gap;
			this.addRenderableWidget(Ui.button(Ui.pct(s.volume), b -> {
				s.volume = Ui.nextVolume(s.volume);
				SwapConfig.save();
				b.setMessage(Component.literal(Ui.pct(s.volume)));
			}, x, y, wVol, 20));
			x += wVol + gap;
			this.addRenderableWidget(Ui.button("\u25B6", b -> {
				if (!s.sound.isBlank()) SoundPlayer.test(false, s.sound, s.volume);
			}, x, y, wTest, 20));
			y += 22;
		}

		this.addRenderableWidget(Ui.button("Volume van andere spelers (shield/totem): " + Ui.pct(cfg.othersVolume), b -> {
			cfg.othersVolume = Ui.nextVolume(cfg.othersVolume);
			SwapConfig.save();
			b.setMessage(Component.literal("Volume van andere spelers (shield/totem): " + Ui.pct(cfg.othersVolume)));
		}, x0, y + 4, rowW, 20));

		int bw = (rowW - 2 * gap) / 3;
		int by = this.height - 28;
		this.addRenderableWidget(Ui.button("Bibliotheek", b -> this.minecraft.setScreen(new LibraryScreen(this)), x0, by, bw, 20));
		this.addRenderableWidget(Ui.button("Soundtracks", b -> this.minecraft.setScreen(new MusicScreen(this)), x0 + bw + gap, by, bw, 20));
		this.addRenderableWidget(Ui.button("Klaar", b -> this.onClose(), x0 + 2 * (bw + gap), by, rowW - 2 * (bw + gap), 20));
	}

	private static Component nameLabel(EventType type, SwapConfig.EventSetting s) {
		return Component.literal(type.label).withStyle(s.enabled ? ChatFormatting.GREEN : ChatFormatting.RED);
	}

	private static Component soundLabel(EventType type, SwapConfig.EventSetting s) {
		if (s.sound.isBlank()) {
			return Component.literal(type.replacesVanilla ? "Standaard (vanilla)" : "Geen geluid").withStyle(ChatFormatting.GRAY);
		}
		Component c = Component.literal(s.sound);
		return SoundLibrary.exists(false, s.sound) ? c : Component.literal(s.sound + " (mist!)").withStyle(ChatFormatting.RED);
	}

	private static void cycleSound(SwapConfig.EventSetting s) {
		List<String> options = new ArrayList<>();
		options.add("");
		options.addAll(SoundLibrary.list(false));
		int idx = options.indexOf(s.sound);
		s.sound = options.get((idx + 1) % options.size());
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
		super.render(graphics, mouseX, mouseY, delta);
		graphics.drawCenteredString(this.font, "Sound Swap", this.width / 2, 12, Ui.WHITE);
		graphics.drawCenteredString(this.font, "Naam = aan/uit  |  geluid = volgende  |  % = volume  |  \u25B6 = testen",
				this.width / 2, 27, Ui.GRAY);
	}

	@Override
	public void onClose() {
		SoundPlayer.stopTest();
		this.minecraft.setScreen(parent);
	}
}
