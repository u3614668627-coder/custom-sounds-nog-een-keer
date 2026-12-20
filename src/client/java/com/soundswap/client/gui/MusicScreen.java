package com.soundswap.client.gui;

import java.util.List;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import com.soundswap.client.MusicPlayer;
import com.soundswap.client.SoundLibrary;
import com.soundswap.client.SwapConfig;

/** Soundtracks: on/off, shuffle, repeat, volume and picking a track. */
public final class MusicScreen extends Screen {
	private static final int ROW_H = 22;

	private final Screen parent;
	private int page;
	private Ui.Frame f;
	private List<String> tracks = List.of();
	private int listLabelY, listTop, firstIndex, visibleRows, pageLabelY, pages;

	public MusicScreen(Screen parent) {
		super(Component.literal("Soundtracks"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		SwapConfig.MusicSettings m = SwapConfig.get().music;
		f = Ui.frame(this.width, this.height);
		tracks = SoundLibrary.list(true);
		int gap = 4;
		int third = (f.iw() - 2 * gap) / 3;
		int half = (f.iw() - gap) / 2;

		int y = f.py() + 40;
		this.addRenderableWidget(Ui.button(Ui.onOff("Music", m.enabled), b -> {
			m.enabled = !m.enabled;
			SwapConfig.save();
			if (!m.enabled) MusicPlayer.stopCurrent();
			b.setMessage(Ui.onOff("Music", m.enabled));
		}, f.ix(), y, third, 20));
		this.addRenderableWidget(Ui.button(Ui.onOff("Shuffle", m.shuffle), b -> {
			m.shuffle = !m.shuffle;
			SwapConfig.save();
			b.setMessage(Ui.onOff("Shuffle", m.shuffle));
		}, f.ix() + third + gap, y, third, 20));
		this.addRenderableWidget(Ui.button(Ui.onOff("Repeat", m.loop), b -> {
			m.loop = !m.loop;
			SwapConfig.save();
			b.setMessage(Ui.onOff("Repeat", m.loop));
		}, f.ix() + 2 * (third + gap), y, f.iw() - 2 * (third + gap), 20));

		y += 24;
		this.addRenderableWidget(Ui.button("Volume " + Ui.pct(m.volume), b -> {
			m.volume = Ui.nextVolume(m.volume);
			SwapConfig.save();
			b.setMessage(Component.literal("Volume " + Ui.pct(m.volume)));
		}, f.ix(), y, half, 20));
		this.addRenderableWidget(Ui.button(Ui.onOff("Mute vanilla", m.muteVanillaMusic), b -> {
			m.muteVanillaMusic = !m.muteVanillaMusic;
			SwapConfig.save();
			b.setMessage(Ui.onOff("Mute vanilla", m.muteVanillaMusic));
		}, f.ix() + half + gap, y, f.iw() - half - gap, 20));

		y += 24;
		this.addRenderableWidget(Ui.button("<< Previous", b -> MusicPlayer.previous(), f.ix(), y, half, 20));
		this.addRenderableWidget(Ui.button("Next >>", b -> MusicPlayer.next(), f.ix() + half + gap, y, f.iw() - half - gap, 20));

		listLabelY = y + 28;
		listTop = listLabelY + 14;
		int backY = f.bottom() - 26;
		int pagingY = backY - 24;
		int listBottom = pagingY - 4;
		visibleRows = Math.max(1, (listBottom - listTop) / ROW_H);
		pages = Math.max(1, (tracks.size() + visibleRows - 1) / visibleRows);
		if (page >= pages) page = pages - 1;
		firstIndex = page * visibleRows;

		int ly = listTop;
		for (int i = firstIndex; i < Math.min(tracks.size(), firstIndex + visibleRows); i++) {
			String name = tracks.get(i);
			this.addRenderableWidget(Ui.button("\u25B6", b -> {
				MusicPlayer.play(name);
				this.rebuildWidgets();
			}, f.ix() + f.iw() - 20, ly, 20, 20));
			ly += ROW_H;
		}

		pageLabelY = pagingY + 6;
		this.addRenderableWidget(Ui.button("<", b -> turnPage(-1), f.ix(), pagingY, 30, 20));
		this.addRenderableWidget(Ui.button(">", b -> turnPage(1), f.ix() + f.iw() - 30, pagingY, 30, 20));
		this.addRenderableWidget(Ui.button("Back", b -> this.onClose(), f.ix(), backY, f.iw(), 20));
	}

	private void turnPage(int dir) {
		int target = page + dir;
		if (target < 0 || target >= pages) return;
		page = target;
		this.rebuildWidgets();
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		Ui.panel(g, f);
		String now = MusicPlayer.nowPlaying();
		if (!now.isEmpty()) {
			Ui.header(g, this.font, f, "Soundtracks", "Now playing: " + Ui.stripExt(now), Ui.GREEN);
		} else if (!MusicPlayer.status.isEmpty()) {
			Ui.header(g, this.font, f, "Soundtracks", MusicPlayer.status, Ui.RED);
		} else {
			Ui.header(g, this.font, f, "Soundtracks", "Plays as soon as you are in a world", Ui.GRAY);
		}

		g.drawString(this.font, "Tracks", f.ix(), listLabelY, Ui.GRAY);
		String count = tracks.isEmpty() ? "empty" : (firstIndex + 1) + "-" + Math.min(tracks.size(), firstIndex + visibleRows) + " of " + tracks.size();
		g.drawString(this.font, count, f.ix() + f.iw() - this.font.width(count), listLabelY, Ui.DIM);

		int ly = listTop;
		for (int i = firstIndex; i < Math.min(tracks.size(), firstIndex + visibleRows); i++) {
			if ((i - firstIndex) % 2 == 0) Ui.stripe(g, f, ly - 1, ROW_H);
			boolean playing = tracks.get(i).equals(now);
			g.drawString(this.font, Ui.fit(this.font, Ui.stripExt(tracks.get(i)), f.iw() - 30), f.ix() + 2, ly + 6, playing ? Ui.GREEN : Ui.WHITE);
			ly += ROW_H;
		}
		if (tracks.isEmpty()) {
			g.drawString(this.font, "No tracks yet. Add them via Library.", f.ix() + 2, listTop + 6, Ui.DIM);
		}
		g.drawCenteredString(this.font, (page + 1) + " / " + pages, this.width / 2, pageLabelY, Ui.GRAY);

		super.render(g, mouseX, mouseY, delta);
	}

	@Override
	public void onClose() {
		this.minecraft.setScreen(parent);
	}
}
