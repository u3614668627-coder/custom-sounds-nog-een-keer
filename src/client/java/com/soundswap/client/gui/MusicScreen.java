package com.soundswap.client.gui;

import java.util.List;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import com.soundswap.client.MusicPlayer;
import com.soundswap.client.SoundLibrary;
import com.soundswap.client.SwapConfig;

/** Soundtracks: aan/uit, shuffle, herhalen, volume en een nummer kiezen. */
public final class MusicScreen extends Screen {
	private final Screen parent;
	private int page;

	public MusicScreen(Screen parent) {
		super(Component.literal("Soundtracks"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		SwapConfig.MusicSettings m = SwapConfig.get().music;
		List<String> tracks = SoundLibrary.list(true);
		int rowW = Math.min(this.width - 20, 400);
		int x0 = (this.width - rowW) / 2;
		int gap = 2;
		int half = (rowW - gap) / 2;
		int xr = x0 + half + gap;
		int wr = rowW - half - gap;

		int y = 34;
		this.addRenderableWidget(Ui.button(Ui.onOff("Soundtracks", m.enabled), b -> {
			m.enabled = !m.enabled;
			SwapConfig.save();
			if (!m.enabled) MusicPlayer.stopCurrent();
			b.setMessage(Ui.onOff("Soundtracks", m.enabled));
		}, x0, y, half, 20));
		this.addRenderableWidget(Ui.button(Ui.onOff("Shuffle", m.shuffle), b -> {
			m.shuffle = !m.shuffle;
			SwapConfig.save();
			b.setMessage(Ui.onOff("Shuffle", m.shuffle));
		}, xr, y, wr, 20));

		y += 24;
		this.addRenderableWidget(Ui.button(Ui.onOff("Herhalen", m.loop), b -> {
			m.loop = !m.loop;
			SwapConfig.save();
			b.setMessage(Ui.onOff("Herhalen", m.loop));
		}, x0, y, half, 20));
		this.addRenderableWidget(Ui.button("Volume: " + Ui.pct(m.volume), b -> {
			m.volume = Ui.nextVolume(m.volume);
			SwapConfig.save();
			b.setMessage(Component.literal("Volume: " + Ui.pct(m.volume)));
		}, xr, y, wr, 20));

		y += 24;
		this.addRenderableWidget(Ui.button(Ui.onOff("Vanilla-muziek dempen", m.muteVanillaMusic), b -> {
			m.muteVanillaMusic = !m.muteVanillaMusic;
			SwapConfig.save();
			b.setMessage(Ui.onOff("Vanilla-muziek dempen", m.muteVanillaMusic));
		}, x0, y, rowW, 20));

		y += 24;
		this.addRenderableWidget(Ui.button("<< Vorige", b -> MusicPlayer.previous(), x0, y, half, 20));
		this.addRenderableWidget(Ui.button("Volgende >>", b -> MusicPlayer.next(), xr, y, wr, 20));

		int listTop = y + 36;
		int listBottom = this.height - 66;
		int rows = Math.max(1, (listBottom - listTop) / 22);
		int pages = Math.max(1, (tracks.size() + rows - 1) / rows);
		if (page >= pages) page = pages - 1;

		int ly = listTop;
		for (int i = page * rows; i < Math.min(tracks.size(), (page + 1) * rows); i++) {
			String name = tracks.get(i);
			this.addRenderableWidget(Ui.button("\u25B6  " + name, b -> {
				MusicPlayer.play(name);
				this.rebuildWidgets();
			}, x0, ly, rowW, 20));
			ly += 22;
		}

		int py = this.height - 50;
		this.addRenderableWidget(Ui.button("<", b -> {
			if (page > 0) {
				page--;
				this.rebuildWidgets();
			}
		}, x0, py, 30, 20));
		final int lastPage = pages - 1;
		this.addRenderableWidget(Ui.button(">", b -> {
			if (page < lastPage) {
				page++;
				this.rebuildWidgets();
			}
		}, x0 + rowW - 30, py, 30, 20));
		this.addRenderableWidget(Ui.button("Terug", b -> this.onClose(), x0, this.height - 26, rowW, 20));
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
		super.render(graphics, mouseX, mouseY, delta);
		int rowW = Math.min(this.width - 20, 400);
		int x0 = (this.width - rowW) / 2;
		graphics.drawCenteredString(this.font, "Soundtracks", this.width / 2, 10, Ui.WHITE);
		graphics.drawCenteredString(this.font, "Speelt af zodra je in een wereld zit", this.width / 2, 22, Ui.GRAY);

		String now = MusicPlayer.nowPlaying();
		int ny = 34 + 24 * 4 + 6;
		if (!now.isEmpty()) {
			graphics.drawString(this.font, "Nu: " + now, x0, ny, Ui.GREEN);
		} else if (!MusicPlayer.status.isEmpty()) {
			graphics.drawString(this.font, MusicPlayer.status, x0, ny, Ui.RED);
		} else {
			graphics.drawString(this.font, "Kies een nummer (voeg er meer toe via Bibliotheek):", x0, ny, Ui.GRAY);
		}
		graphics.drawString(this.font, "Let op: Minecraft's muziekvolume moet boven 0 staan.", x0, this.height - 62, Ui.GRAY);
	}

	@Override
	public void onClose() {
		this.minecraft.setScreen(parent);
	}
}
