package com.soundswap.client;

import java.util.List;
import java.util.Random;

import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundSource;

import com.soundswap.SoundSwap;

/** Speelt jouw soundtracks (config/soundswap/music) af terwijl je in een wereld zit. */
public final class MusicPlayer {
	private static final Random RNG = new Random();

	private static SwapSoundInstance current;
	private static ControlledStream currentStream;
	private static String currentName = "";
	private static int ticksSinceStart;
	private static int failures;
	private static int cooldown;

	/** Laatste melding voor in het menu. */
	public static String status = "";

	public static boolean isActive() {
		return current != null;
	}

	public static String nowPlaying() {
		return current != null ? currentName : "";
	}

	/** Elke client-tick aanroepen. */
	public static void tick(Minecraft mc) {
		SwapConfig.MusicSettings m = SwapConfig.get().music;
		boolean inWorld = mc.level != null && mc.player != null;
		if (!m.enabled || !inWorld) {
			stopCurrent();
			failures = 0;
			return;
		}

		if (current != null) {
			ticksSinceStart++;
			current.setVolume(m.volume);
			if (!currentStream.isClosed()) return;

			// Het nummer is afgelopen (of kon niet starten).
			boolean failed = ticksSinceStart < 20;
			current = null;
			currentStream = null;
			if (failed && ++failures >= 3) {
				disable("Afspelen lukt niet. Is Minecraft's muziekvolume aan en het bestand geldig?");
				return;
			}
			if (!failed) failures = 0;
			advance(1);
			return;
		}

		if (cooldown > 0) {
			cooldown--;
			return;
		}
		advance(1);
	}

	/** Start een specifiek nummer (en zet soundtracks aan). */
	public static void play(String name) {
		SwapConfig.MusicSettings m = SwapConfig.get().music;
		m.enabled = true;
		SwapConfig.save();
		List<String> tracks = SoundLibrary.list(true);
		int i = tracks.indexOf(name);
		if (i >= 0) startIndex(tracks, i);
	}

	public static void next() {
		enableIfNeeded();
		advance(1);
	}

	public static void previous() {
		enableIfNeeded();
		advance(-1);
	}

	public static void stopCurrent() {
		if (current != null) {
			currentStream.requestStop();
			Minecraft.getInstance().getSoundManager().stop(current);
			current = null;
			currentStream = null;
		}
	}

	private static void enableIfNeeded() {
		SwapConfig.MusicSettings m = SwapConfig.get().music;
		if (!m.enabled) {
			m.enabled = true;
			SwapConfig.save();
		}
	}

	private static void disable(String message) {
		SwapConfig.get().music.enabled = false;
		SwapConfig.save();
		stopCurrent();
		status = message;
	}

	private static void advance(int dir) {
		SwapConfig.MusicSettings m = SwapConfig.get().music;
		List<String> tracks = SoundLibrary.list(true);
		if (tracks.isEmpty()) {
			disable("Geen soundtracks gevonden. Voeg er een toe via Bibliotheek.");
			return;
		}
		int size = tracks.size();
		int idx = tracks.indexOf(currentName);
		int next;
		if (m.shuffle) {
			next = RNG.nextInt(size);
			if (size > 1) {
				while (next == idx) next = RNG.nextInt(size);
			}
		} else {
			next = idx + dir;
			if (next >= size) {
				if (!m.loop) {
					disable("Playlist is klaar.");
					return;
				}
				next = 0;
			}
			if (next < 0) next = size - 1;
		}
		startIndex(tracks, next);
	}

	private static void startIndex(List<String> tracks, int index) {
		stopCurrent();
		String name = tracks.get(index);
		currentName = name;
		try {
			SwapConfig.MusicSettings m = SwapConfig.get().music;
			ControlledStream s = new ControlledStream(AudioFiles.open(SoundLibrary.resolve(true, name)));
			SwapSoundInstance inst = new SwapSoundInstance(SoundSource.MUSIC, s, m.volume);
			Minecraft.getInstance().getSoundManager().play(inst);
			current = inst;
			currentStream = s;
			ticksSinceStart = 0;
			status = "";
		} catch (Exception e) {
			SoundSwap.LOGGER.warn("Kon soundtrack {} niet starten: {}", name, e.toString());
			status = "Kon " + name + " niet afspelen: " + e.getMessage();
			cooldown = 10;
			if (++failures >= 3) disable(status);
		}
	}

	private MusicPlayer() {
	}
}
