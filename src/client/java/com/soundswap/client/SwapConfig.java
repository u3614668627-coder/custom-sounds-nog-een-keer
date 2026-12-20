package com.soundswap.client;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import com.soundswap.SoundSwap;

/** Settings, stored in config/soundswap/config.json. */
public final class SwapConfig {
	public static final class EventSetting {
		public boolean enabled;
		/** File name in config/soundswap/sounds. Empty = default Minecraft sound. */
		public String sound = "";
		public float volume = 1.0f;
		/** On = a random sound from the "pool" list on every event, instead of the single sound above. */
		public boolean shuffle = false;
		public List<String> pool = new ArrayList<>();

		private transient String lastPick = "";

		private List<String> existingPool() {
			List<String> ok = new ArrayList<>();
			if (pool != null) {
				for (String p : pool) {
					if (SoundLibrary.exists(false, p)) ok.add(p);
				}
			}
			return ok;
		}

		public int poolCount() {
			return existingPool().size();
		}

		/** Is there something to play (the chosen sound, or at least one existing sound in the shuffle list)? */
		public boolean hasSound() {
			return shuffle ? !existingPool().isEmpty() : SoundLibrary.exists(false, sound);
		}

		/** The sound to play now. In shuffle mode random, never the same twice in a row. */
		public String pick() {
			if (!shuffle) return sound;
			List<String> ok = existingPool();
			if (ok.isEmpty()) return "";
			String choice = ok.get(RNG.nextInt(ok.size()));
			if (ok.size() > 1) {
				while (choice.equals(lastPick)) choice = ok.get(RNG.nextInt(ok.size()));
			}
			lastPick = choice;
			return choice;
		}
	}

	public static final class MusicSettings {
		public boolean enabled = false;
		public boolean shuffle = true;
		public boolean loop = true;
		public float volume = 0.7f;
		public boolean muteVanillaMusic = true;
	}

	private static final Random RNG = new Random();
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static SwapConfig instance = new SwapConfig();

	/** Which version of the bundled sounds has been extracted already (new version = fill in missing files). */
	public int defaultsVersion = 0;
	/** How far (in blocks) you hear other players' shield/totem sounds. */
	public float hearRange = 24f;
	/** Extra volume factor for sounds caused by other players (shield/totem). */
	public float othersVolume = 1.0f;
	public Map<String, EventSetting> events = new LinkedHashMap<>();
	public MusicSettings music = new MusicSettings();

	public static SwapConfig get() {
		return instance;
	}

	public EventSetting event(EventType type) {
		return events.computeIfAbsent(type.name(), k -> {
			EventSetting s = new EventSetting();
			s.enabled = type.defaultEnabled;
			s.sound = type.defaultSound;
			return s;
		});
	}

	private static Path file() {
		return SoundLibrary.root().resolve("config.json");
	}

	public static synchronized void load() {
		SwapConfig loaded = null;
		try {
			Path f = file();
			if (Files.exists(f)) {
				loaded = GSON.fromJson(Files.readString(f), SwapConfig.class);
			}
		} catch (Exception e) {
			SoundSwap.LOGGER.warn("Could not read config.json, using defaults", e);
		}
		instance = loaded != null ? loaded : new SwapConfig();
		instance.fix();
		save();
	}

	public static synchronized void save() {
		try {
			Files.createDirectories(SoundLibrary.root());
			Files.writeString(file(), GSON.toJson(instance));
		} catch (Exception e) {
			SoundSwap.LOGGER.warn("Could not save config.json", e);
		}
	}

	private void fix() {
		if (events == null) events = new LinkedHashMap<>();
		if (music == null) music = new MusicSettings();
		if (hearRange < 1f) hearRange = 24f;
		othersVolume = Math.max(0f, Math.min(2f, othersVolume));
		music.volume = Math.max(0f, Math.min(2f, music.volume));
		for (EventType t : EventType.values()) {
			EventSetting s = event(t);
			if (s.sound == null) s.sound = "";
			if (s.pool == null) s.pool = new ArrayList<>();
			s.volume = Math.max(0f, Math.min(2f, s.volume));
		}
	}
}
