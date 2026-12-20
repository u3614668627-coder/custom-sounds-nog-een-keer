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

/** Main screen: per event on/off, choose a sound, volume and test. */
public final class SwapScreen extends Screen {
	private record Row(int y, EventType type, SwapConfig.EventSetting setting) {
	}

	private final Screen parent;
	private final List<Row> rows = new ArrayList<>();
	private Ui.Frame f;
	private int xToggle, xLabel, wLabel, xSound, wSound, xVol, xPlay, othersY;

	public SwapScreen(Screen parent) {
		super(Component.literal("Sound Swap"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		SwapConfig cfg = SwapConfig.get();
		rows.clear();
		f = Ui.frame(this.width, this.height);

		int gap = 4, wToggle = 36, wVol = 40, wPlay = 20;
		int rest = f.iw() - wToggle - wVol - wPlay - 4 * gap;
		wLabel = rest * 45 / 100;
		wSound = rest - wLabel;
		xToggle = f.ix();
		xLabel = xToggle + wToggle + gap;
		xSound = xLabel + wLabel + gap;
		xVol = xSound + wSound + gap;
		xPlay = xVol + wVol + gap;

		int top = f.py() + 52;
		int reserved = 24 + 8 + 26; // button row + spacing + "other players volume" row
		int step = Math.max(21, Math.min(25, (f.bottom() - reserved - top) / EventType.values().length));

		int y = top;
		for (EventType type : EventType.values()) {
			SwapConfig.EventSetting s = cfg.event(type);
			rows.add(new Row(y, type, s));

			this.addRenderableWidget(Ui.button(Ui.toggle(s.enabled), b -> {
				s.enabled = !s.enabled;
				SwapConfig.save();
				b.setMessage(Ui.toggle(s.enabled));
			}, xToggle, y, wToggle, 20));
			this.addRenderableWidget(Ui.button(soundLabel(type, s), b -> this.minecraft.setScreen(new SoundPickerScreen(this, type)),
					xSound, y, wSound, 20));
			this.addRenderableWidget(Ui.button(Ui.pct(s.volume), b -> {
				s.volume = Ui.nextVolume(s.volume);
				SwapConfig.save();
				b.setMessage(Component.literal(Ui.pct(s.volume)));
			}, xVol, y, wVol, 20));
			this.addRenderableWidget(Ui.button("\u25B6", b -> {
				if (s.hasSound()) SoundPlayer.test(false, s.pick(), s.volume);
			}, xPlay, y, wPlay, 20));
			y += step;
		}

		othersY = y + 4;
		this.addRenderableWidget(Ui.button(Ui.pct(cfg.othersVolume), b -> {
			cfg.othersVolume = Ui.nextVolume(cfg.othersVolume);
			SwapConfig.save();
			b.setMessage(Component.literal(Ui.pct(cfg.othersVolume)));
		}, xVol, othersY, wVol, 20));

		int gap2 = 4;
		int bw = (f.iw() - 2 * gap2) / 3;
		int by = f.bottom() - 26;
		this.addRenderableWidget(Ui.button("Library", b -> this.minecraft.setScreen(new LibraryScreen(this)), f.ix(), by, bw, 20));
		this.addRenderableWidget(Ui.button("Soundtracks", b -> this.minecraft.setScreen(new MusicScreen(this)), f.ix() + bw + gap2, by, bw, 20));
		this.addRenderableWidget(Ui.button("Close", b -> this.onClose(), f.ix() + 2 * (bw + gap2), by, f.iw() - 2 * (bw + gap2), 20));
	}

	private Component soundLabel(EventType type, SwapConfig.EventSetting s) {
		if (s.shuffle) {
			return Component.literal("Shuffle (" + s.poolCount() + ")").withStyle(ChatFormatting.YELLOW);
		}
		if (s.sound.isBlank()) {
			return Component.literal(type.replacesVanilla ? "Default" : "None").withStyle(ChatFormatting.GRAY);
		}
		String name = Ui.fit(this.font, Ui.stripExt(s.sound), wSound - 12);
		return SoundLibrary.exists(false, s.sound) ? Component.literal(name) : Component.literal(name).withStyle(ChatFormatting.RED);
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		Ui.panel(g, f);
		Ui.header(g, this.font, f, "Sound Swap", "Click a sound to choose it or shuffle", Ui.GRAY);

		g.drawString(this.font, "EVENT", xToggle, f.py() + 40, Ui.DIM);
		g.drawString(this.font, "SOUND", xSound, f.py() + 40, Ui.DIM);
		g.drawString(this.font, "VOL.", xVol, f.py() + 40, Ui.DIM);

		int i = 0;
		for (Row r : rows) {
			if (i++ % 2 == 0) Ui.stripe(g, f, r.y() - 1, 22);
			g.drawString(this.font, Ui.fit(this.font, r.type().label, wLabel), xLabel, r.y() + 6,
					r.setting().enabled ? Ui.WHITE : Ui.DIM);
		}
		g.drawString(this.font, "Volume of other players", xToggle, othersY + 6, Ui.GRAY);

		super.render(g, mouseX, mouseY, delta);
	}

	@Override
	public void onClose() {
		SoundPlayer.stopTest();
		this.minecraft.setScreen(parent);
	}
}
