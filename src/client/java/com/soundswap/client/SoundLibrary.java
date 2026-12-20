package com.soundswap.client;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import net.fabricmc.loader.api.FabricLoader;

import com.soundswap.SoundSwap;

/** Beheert de mappen config/soundswap/sounds (effecten) en config/soundswap/music (soundtracks). */
public final class SoundLibrary {
	private static final String[] DEFAULT_EFFECTS = {"shield_crack.wav", "totem_pop.wav", "kill_ding.wav", "died_sad.wav", "crystal_hit.wav", "hit_tick.wav"};
	private static final int DEFAULTS_VERSION = 2;
	private static final String[] DEFAULT_MUSIC = {"demo_ambient.wav"};

	public static Path root() {
		return FabricLoader.getInstance().getConfigDir().resolve("soundswap");
	}

	public static Path dir(boolean music) {
		return root().resolve(music ? "music" : "sounds");
	}

	public static boolean isSupported(String name) {
		String n = name.toLowerCase(Locale.ROOT);
		return n.endsWith(".ogg") || n.endsWith(".wav");
	}

	public static List<String> list(boolean music) {
		try (Stream<Path> s = Files.list(dir(music))) {
			return s.filter(Files::isRegularFile)
					.map(p -> p.getFileName().toString())
					.filter(SoundLibrary::isSupported)
					.sorted(String.CASE_INSENSITIVE_ORDER)
					.toList();
		} catch (IOException e) {
			return List.of();
		}
	}

	/** Geeft het volledige pad binnen de map, of null als de naam ongeldig is. */
	public static Path resolve(boolean music, String name) {
		if (name == null || name.isBlank()) return null;
		Path base = dir(music).toAbsolutePath().normalize();
		Path p = base.resolve(name).normalize();
		return p.startsWith(base) ? p : null;
	}

	public static boolean exists(boolean music, String name) {
		Path p = resolve(music, name);
		return p != null && Files.isRegularFile(p);
	}

	/** Haalt aanhalingstekens weg (Windows "Kopieer als pad" zet er die omheen). */
	public static String cleanPath(String raw) {
		String s = raw == null ? "" : raw.trim();
		if (s.length() >= 2 && (s.startsWith("\"") && s.endsWith("\"") || s.startsWith("'") && s.endsWith("'"))) {
			s = s.substring(1, s.length() - 1).trim();
		}
		return s;
	}

	/** Kopieert een bestand naar de bibliotheek. Geeft de nieuwe bestandsnaam terug. */
	public static String importFile(Path src, boolean music) throws IOException {
		String name = src.getFileName().toString();
		if (!isSupported(name)) {
			throw new IOException("Alleen .ogg en .wav worden ondersteund (zet mp3 eerst om): " + name);
		}
		if (!Files.isRegularFile(src)) {
			throw new IOException("Bestand niet gevonden: " + src);
		}
		Files.createDirectories(dir(music));
		String clean = name.replaceAll("[^A-Za-z0-9._() -]", "_");
		int dot = clean.lastIndexOf('.');
		String stem = dot > 0 ? clean.substring(0, dot) : clean;
		String ext = dot > 0 ? clean.substring(dot) : "";
		Path target = dir(music).resolve(clean);
		int i = 2;
		while (Files.exists(target)) {
			target = dir(music).resolve(stem + "_" + i + ext);
			i++;
		}
		Files.copy(src, target, StandardCopyOption.COPY_ATTRIBUTES);
		return target.getFileName().toString();
	}

	public static boolean delete(boolean music, String name) {
		try {
			Path p = resolve(music, name);
			return p != null && Files.deleteIfExists(p);
		} catch (IOException e) {
			return false;
		}
	}

	/** Zet de meegeleverde voorbeeldgeluiden de eerste keer in de mappen. */
	public static void ensureDefaults() {
		try {
			Files.createDirectories(dir(false));
			Files.createDirectories(dir(true));
		} catch (IOException e) {
			SoundSwap.LOGGER.warn("Kon mappen niet aanmaken", e);
			return;
		}
		SwapConfig cfg = SwapConfig.get();
		if (cfg.defaultsVersion >= DEFAULTS_VERSION) return;
		for (String n : DEFAULT_EFFECTS) extract("sounds", n, dir(false));
		for (String n : DEFAULT_MUSIC) extract("music", n, dir(true));
		cfg.defaultsVersion = DEFAULTS_VERSION;
		SwapConfig.save();
	}

	private static void extract(String folder, String name, Path targetDir) {
		Path target = targetDir.resolve(name);
		if (Files.exists(target)) return;
		try (InputStream in = SoundLibrary.class.getResourceAsStream("/assets/soundswap/defaults/" + folder + "/" + name)) {
			if (in != null) Files.copy(in, target);
		} catch (IOException e) {
			SoundSwap.LOGGER.warn("Kon standaardgeluid {} niet uitpakken", name, e);
		}
	}

	/** Opent de map in Verkenner / Finder / bestandsbeheer. */
	public static void openFolder(boolean music) {
		try {
			Path d = dir(music).toAbsolutePath();
			Files.createDirectories(d);
			String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
			ProcessBuilder pb;
			if (os.contains("win")) pb = new ProcessBuilder("explorer.exe", d.toString());
			else if (os.contains("mac")) pb = new ProcessBuilder("open", d.toString());
			else pb = new ProcessBuilder("xdg-open", d.toString());
			pb.start();
		} catch (Exception e) {
			SoundSwap.LOGGER.warn("Kon map niet openen", e);
		}
	}

	private SoundLibrary() {
	}
}
