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

/** Add sounds (paste a path, drag & drop, microphone) and browse your library. */
public final class LibraryScreen extends Screen {
	private final Screen parent;
	private boolean music;
	private int page;
	private String status = "";
	private boolean statusOk = true;
	private String savedPath = "";
	private String pendingDelete = null;
	private EditBox pathBox;

	private Ui.Frame f;
	private List<String> files = List.of();
	private int listTop, firstIndex, visibleRows, tabY, listLabelY, pageLabelY, statusY, pages;
	private static final int ROW_H = 22;

	public LibraryScreen(Screen parent) {
		super(Component.literal("Library"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		f = Ui.frame(this.width, this.height);
		files = SoundLibrary.list(music);
		int gap = 4;
		int half = (f.iw() - gap) / 2;

		// Tabs
		tabY = f.py() + 40;
		int nEff = SoundLibrary.list(false).size();
		int nMus = SoundLibrary.list(true).size();
		this.addRenderableWidget(Ui.button(tabLabel("Sound effects (" + nEff + ")", !music), b -> switchTab(false), f.ix(), tabY, half, 20));
		this.addRenderableWidget(Ui.button(tabLabel("Soundtracks (" + nMus + ")", music), b -> switchTab(true), f.ix() + half + gap, tabY, f.iw() - half - gap, 20));

		// Import
		int y = tabY + 28;
		pathBox = new EditBox(this.font, f.ix(), y, f.iw() - 84, 20, Component.literal("Pad"));
		pathBox.setMaxLength(512);
		pathBox.setValue(savedPath);
		this.addRenderableWidget(pathBox);
		this.addRenderableWidget(Ui.button("Add", b -> {
			String raw = SoundLibrary.cleanPath(pathBox.getValue());
			if (raw.isEmpty()) {
				setStatus("Paste the path to an .ogg or .wav file first.", false);
				return;
			}
			try {
				importAll(List.of(Path.of(raw)));
			} catch (Exception e) {
				setStatus("Invalid path: " + raw, false);
			}
		}, f.ix() + f.iw() - 80, y, 80, 20));

		// Record + folder
		y += 34;
		boolean rec = MicRecorder.isRecording();
		this.addRenderableWidget(Ui.button(
				rec ? Component.literal("Stop recording").withStyle(ChatFormatting.RED) : Component.literal("Record your voice"),
				b -> toggleRecording(), f.ix(), y, half, 20));
		this.addRenderableWidget(Ui.button("Open folder", b -> SoundLibrary.openFolder(music), f.ix() + half + gap, y, f.iw() - half - gap, 20));

		// List
		listLabelY = y + 28;
		listTop = listLabelY + 14;
		int backY = f.bottom() - 26;
		int pagingY = backY - 24;
		statusY = pagingY - 13;
		int listBottom = statusY - 3;
		visibleRows = Math.max(1, (listBottom - listTop) / ROW_H);
		pages = Math.max(1, (files.size() + visibleRows - 1) / visibleRows);
		if (page >= pages) page = pages - 1;
		firstIndex = page * visibleRows;

		int ly = listTop;
		for (int i = firstIndex; i < Math.min(files.size(), firstIndex + visibleRows); i++) {
			String name = files.get(i);
			int delX = f.ix() + f.iw() - 20;
			this.addRenderableWidget(Ui.button("\u25B6", b -> SoundPlayer.test(music, name, 1.0f), delX - 24, ly, 20, 20));
			boolean confirm = name.equals(pendingDelete);
			this.addRenderableWidget(Ui.button(confirm ? Component.literal("?").withStyle(ChatFormatting.RED) : Component.literal("x"), b -> {
				if (name.equals(pendingDelete)) {
					SoundLibrary.delete(music, name);
					pendingDelete = null;
					setStatus("Deleted: " + name, true);
				} else {
					pendingDelete = name;
					savedPath = pathBox.getValue();
					this.rebuildWidgets();
				}
			}, delX, ly, 20, 20));
			ly += ROW_H;
		}

		pageLabelY = pagingY + 6;
		this.addRenderableWidget(Ui.button("<", b -> turnPage(-1), f.ix(), pagingY, 30, 20));
		this.addRenderableWidget(Ui.button(">", b -> turnPage(1), f.ix() + f.iw() - 30, pagingY, 30, 20));
		this.addRenderableWidget(Ui.button("Back", b -> this.onClose(), f.ix(), backY, f.iw(), 20));
	}

	private static Component tabLabel(String text, boolean active) {
		return Component.literal(text).withStyle(active ? ChatFormatting.YELLOW : ChatFormatting.GRAY);
	}

	private void switchTab(boolean toMusic) {
		savedPath = pathBox.getValue();
		music = toMusic;
		page = 0;
		pendingDelete = null;
		this.rebuildWidgets();
	}

	private void turnPage(int dir) {
		int target = page + dir;
		if (target < 0 || target >= pages) return;
		page = target;
		savedPath = pathBox.getValue();
		this.rebuildWidgets();
	}

	private void setStatus(String text, boolean ok) {
		status = text;
		statusOk = ok;
		savedPath = pathBox != null ? pathBox.getValue() : savedPath;
		this.rebuildWidgets();
	}

	private void toggleRecording() {
		savedPath = pathBox.getValue();
		if (MicRecorder.isRecording()) {
			String name = MicRecorder.stop();
			if (name == null) {
				setStatus("The recording was too short or failed.", false);
			} else {
				music = false;
				setStatus("Saved as " + name + ". Now pick it for an event!", true);
			}
		} else {
			String err = MicRecorder.start();
			setStatus(err != null ? err : "", err == null);
		}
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
			String msg = ok == 1 ? "Added: " + last : ok + " files added.";
			if (!music) msg += " Now pick it for an event.";
			if (pathBox != null) pathBox.setValue("");
			savedPath = "";
			setStatus(msg, true);
		} else {
			setStatus(error.isEmpty() ? "Nothing added." : error, false);
		}
	}

	/** Drag files from Explorer / Finder into the Minecraft window. */
	@Override
	public void onFilesDrop(List<Path> paths) {
		importAll(paths);
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		Ui.panel(g, f);
		if (MicRecorder.isRecording()) {
			int s = MicRecorder.seconds();
			Ui.header(g, this.font, f, "Library", String.format("REC %d:%02d - speak now, click Stop recording when you are done", s / 60, s % 60), Ui.RED);
		} else {
			Ui.header(g, this.font, f, "Library", "Drop an .ogg/.wav into this window, paste a path or record your voice", Ui.GRAY);
		}

		int half = (f.iw() - 4) / 2;
		Ui.underline(g, music ? f.ix() + half + 4 : f.ix(), tabY + 21, music ? f.iw() - half - 4 : half);

		g.drawString(this.font, music ? "Your soundtracks" : "Your sound effects", f.ix(), listLabelY, Ui.GRAY);
		String count = files.isEmpty() ? "empty" : (firstIndex + 1) + "-" + Math.min(files.size(), firstIndex + visibleRows) + " of " + files.size();
		g.drawString(this.font, count, f.ix() + f.iw() - this.font.width(count), listLabelY, Ui.DIM);

		int ly = listTop;
		for (int i = firstIndex; i < Math.min(files.size(), firstIndex + visibleRows); i++) {
			if ((i - firstIndex) % 2 == 0) Ui.stripe(g, f, ly - 1, ROW_H);
			g.drawString(this.font, Ui.fit(this.font, Ui.stripExt(files.get(i)), f.iw() - 56), f.ix() + 2, ly + 6, Ui.WHITE);
			ly += ROW_H;
		}
		if (files.isEmpty()) {
			g.drawString(this.font, "Nothing here yet. Add a file above.", f.ix() + 2, listTop + 6, Ui.DIM);
		}

		if (!status.isEmpty()) {
			g.drawCenteredString(this.font, Ui.fit(this.font, status, f.pw() - 16), this.width / 2, statusY, statusOk ? Ui.GREEN : Ui.RED);
		}
		g.drawCenteredString(this.font, (page + 1) + " / " + pages, this.width / 2, pageLabelY, Ui.GRAY);

		super.render(g, mouseX, mouseY, delta);
	}

	@Override
	public void onClose() {
		SoundPlayer.stopTest();
		this.minecraft.setScreen(parent);
	}
}
