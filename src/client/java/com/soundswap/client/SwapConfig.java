package com.soundswap.client;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import com.soundswap.SoundSwap;

/** Instellingen, opgeslagen in config/soundswap/config.json. */
public final class SwapConfig {
	public static final class EventSetting {
		public boolean enabled;
		/** Bestandsnaam in de map config/soundswap/sounds. Leeg = standaard Minecraft-geluid. */
		public String sound = "";
		public float volume = 1.0f;
	}

	public static final class MusicSettings {
		public boolean enabled = false;
		public boolean shuffle = true;
		public boolean loop = true;
		public float volume = 0.7f;
		public boolean muteVanillaMusic = true;
	}

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static SwapConfig instance = new SwapConfig();

	/** Welke versie van de meegeleverde geluiden al is uitgepakt (nieuwe versie = ontbrekende bestanden aanvullen). */
	public int defaultsVersion = 0;
	/** Hoe ver (in blokken) je het geluid van andermans shield/totem hoort. */
	public float hearRange = 24f;
	/** Extra volumefactor voor geluiden die door andere spelers worden veroorzaakt (shield/totem). */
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
			SoundSwap.LOGGER.warn("Kon config.json niet lezen, standaardinstellingen worden gebruikt", e);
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
			SoundSwap.LOGGER.warn("Kon config.json niet opslaan", e);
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
			s.volume = Math.max(0f, Math.min(2f, s.volume));
		}
	}
}
