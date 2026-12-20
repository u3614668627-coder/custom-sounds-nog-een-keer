package com.soundswap.client.gui;

import java.nio.file.Path;
import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import com.soundswap.client.MicRecorder;
import com.soundswap.client.SoundLibrary;
import com.soundswap.client.SoundPlayer;
import com.soundswap.client.SwapConfig;

/** Geluiden toevoegen (pad plakken, slepen, microfoon) en je bibliotheek bekijken. */
public final class LibraryScreen extends Screen {
	private final Screen parent;
	private boolean music;
	private int page;
	private String status = "";
	private String savedPath = "";
	private String pendingDelete = null;
	private EditBox pathBox;
	private int recordLabelY;

	public LibraryScreen(Screen parent) {
		super(Component.literal("Bibliotheek"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		List<String> files = SoundLibrary.list(music);
		int rowW = Math.min(this.width - 20, 400);
		int x0 = (this.width - rowW) / 2;
		int gap = 2;

		int y = 34;
		this.addRenderableWidget(Ui.button("Toevoegen aan: " + (music ? "Soundtracks" : "Geluidseffecten") + "  (klik om te wisselen)", b -> {
			savedPath = pathBox.getValue();
			music = !music;
			page = 0;
			pendingDelete = null;
			this.rebuildWidgets();
		}, x0, y, rowW, 20));

		y += 34;
		pathBox = new EditBox(this.font, x0, y, rowW - 92, 20, Component.literal("Pad"));
		pathBox.setMaxLength(512);
		pathBox.setValue(savedPath);
		this.addRenderableWidget(pathBox);
		this.addRenderableWidget(Ui.button("Importeren", b -> {
			String raw = SoundLibrary.cleanPath(pathBox.getValue());
			if (raw.isEmpty()) {
				status = "Plak eerst het pad naar een .ogg of .wav bestand.";
				return;
			}
			try {
				importAll(List.of(Path.of(raw)));
				pathBox.setValue("");
			} catch (Exception e) {
				status = "Ongeldig pad: " + raw;
			}
		}, x0 + rowW - 90, y, 90, 20));

		y += 24;
		int half = (rowW - gap) / 2;
		boolean rec = MicRecorder.isRecording();
		this.addRenderableWidget(Ui.button(
				rec ? Component.literal("Stop opname").withStyle(ChatFormatting.RED) : Component.literal("Neem stem op (microfoon)"),
				b -> toggleRecording(), x0, y, half, 20));
		this.addRenderableWidget(Ui.button("Open map", b -> SoundLibrary.openFolder(music), x0 + half + gap, y, rowW - half - gap, 20));
		recordLabelY = y + 24;

		int listTop = y + 36;
		int listBottom = this.height - 66;
		int rows = Math.max(1, (listBottom - listTop) / 22);
		int pages = Math.max(1, (files.size() + rows - 1) / rows);
		if (page >= pages) page = pages - 1;

		int ly = listTop;
		for (int i = page * rows; i < Math.min(files.size(), (page + 1) * rows); i++) {
			String name = files.get(i);
			this.addRenderableWidget(Ui.button("\u25B6  " + name, b -> SoundPlayer.test(music, name, 1.0f), x0, ly, rowW - 22, 20));
			boolean confirm = name.equals(pendingDelete);
			this.addRenderableWidget(Ui.button(confirm ? Component.literal("?").withStyle(ChatFormatting.RED) : Component.literal("x"), b -> {
				if (name.equals(pendingDelete)) {
					SoundLibrary.delete(music, name);
					status = "Verwijderd: " + name;
					pendingDelete = null;
					savedPath = pathBox.getValue();
					this.rebuildWidgets();
				} else {
					pendingDelete = name;
					savedPath = pathBox.getValue();
					this.rebuildWidgets();
				}
			}, x0 + rowW - 20, ly, 20, 20));
			ly += 22;
		}

		int py = this.height - 50;
		this.addRenderableWidget(Ui.button("<", b -> {
			if (page > 0) {
				page--;
				savedPath = pathBox.getValue();
				this.rebuildWidgets();
			}
		}, x0, py, 30, 20));
		final int lastPage = pages - 1;
		this.addRenderableWidget(Ui.button(">", b -> {
			if (page < lastPage) {
				page++;
				savedPath = pathBox.getValue();
				this.rebuildWidgets();
			}
		}, x0 + rowW - 30, py, 30, 20));
		this.addRenderableWidget(Ui.button("Terug", b -> this.onClose(), x0, this.height - 26, rowW, 20));
	}

	private void toggleRecording() {
		savedPath = pathBox.getValue();
		if (MicRecorder.isRecording()) {
			String name = MicRecorder.stop();
			if (name == null) {
				status = "Opname was te kort of mislukt.";
			} else {
				status = "Opname bewaard als " + name + " (bij Geluidseffecten). Kies hem nu bij een event!";
				music = false;
			}
		} else {
			String err = MicRecorder.start();
			status = err != null ? err : "";
		}
		this.rebuildWidgets();
	}

	private void importAll(List<Path> paths) {
		int ok = 0;
		String last = "";
		String error = "";
		for (Path p : paths) {
			try {
				last = SoundLibrary.importFile(p, music);
				ok++;
			} catch (Exception e) {
				error = e.getMessage();
			}
		}
		if (ok > 0) {
			status = ok == 1 ? "Toegevoegd: " + last : ok + " bestanden toegevoegd.";
			if (!music) status += " Kies hem nu bij een event.";
		} else {
			status = error.isEmpty() ? "Niets toegevoegd." : error;
		}
		if (pathBox != null) savedPath = pathBox.getValue();
		this.rebuildWidgets();
	}

	/** Bestanden uit Verkenner naar het Minecraft-venster slepen. */
	@Override
	public void onFilesDrop(List<Path> paths) {
		importAll(paths);
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
		super.render(graphics, mouseX, mouseY, delta);
		int rowW = Math.min(this.width - 20, 400);
		int x0 = (this.width - rowW) / 2;
		graphics.drawCenteredString(this.font, "Bibliotheek", this.width / 2, 10, Ui.WHITE);
		graphics.drawCenteredString(this.font, "Sleep .ogg/.wav-bestanden in dit venster, of plak een pad", this.width / 2, 22, Ui.GRAY);
		graphics.drawString(this.font, "Pad naar bestand:", x0, 58, Ui.GRAY);

		if (MicRecorder.isRecording()) {
			int s = MicRecorder.seconds();
			graphics.drawCenteredString(this.font, String.format("REC  %d:%02d  - praat nu, klik op Stop opname als je klaar bent", s / 60, s % 60),
					this.width / 2, recordLabelY, Ui.RED);
		} else {
			graphics.drawString(this.font, music ? "Soundtracks (klik = testen, x = verwijderen):" : "Geluidseffecten (klik = testen, x = verwijderen):",
					x0, recordLabelY, Ui.GRAY);
		}
		if (!status.isEmpty()) {
			graphics.drawCenteredString(this.font, status, this.width / 2, this.height - 62, Ui.GREEN);
		}
	}

	@Override
	public void onClose() {
		SoundPlayer.stopTest();
		this.minecraft.setScreen(parent);
	}
}
