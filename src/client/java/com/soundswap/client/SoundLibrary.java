package com.soundswap.client;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import net.fabricmc.loader.api.FabricLoader;

import com.soundswap.SoundSwap;

/** Manages the folders config/soundswap/sounds (effects) and config/soundswap/music (soundtracks). */
public final class SoundLibrary {
	private static final int DEFAULTS_VERSION = 4;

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

	/** Returns the full path inside the folder, or null if the name is invalid. */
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

	/** Strips quotes (Windows "Copy as path" wraps the path in them). */
	public static String cleanPath(String raw) {
		String s = raw == null ? "" : raw.trim();
		if (s.length() >= 2 && (s.startsWith("\"") && s.endsWith("\"") || s.startsWith("'") && s.endsWith("'"))) {
			s = s.substring(1, s.length() - 1).trim();
		}
		return s;
	}

	/** Copies a file into the library. Returns the new file name. */
	public static String importFile(Path src, boolean music) throws IOException {
		String name = src.getFileName().toString();
		if (!isSupported(name)) {
			throw new IOException("Only .ogg and .wav are supported (convert mp3 first): " + name);
		}
		if (!Files.isRegularFile(src)) {
			throw new IOException("File not found: " + src);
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

	/** Copies the bundled example sounds into the folders (the first time). */
	public static void ensureDefaults() {
		try {
			Files.createDirectories(dir(false));
			Files.createDirectories(dir(true));
		} catch (IOException e) {
			SoundSwap.LOGGER.warn("Could not create folders", e);
			return;
		}
		SwapConfig cfg = SwapConfig.get();
		if (cfg.defaultsVersion >= DEFAULTS_VERSION) return;
		for (String n : readIndex("sounds")) extract("sounds", n, dir(false));
		for (String n : readIndex("music")) extract("music", n, dir(true));
		cfg.defaultsVersion = DEFAULTS_VERSION;
		SwapConfig.save();
	}

	/** Reads the list of bundled files (index.txt) from the mod. */
	private static List<String> readIndex(String folder) {
		try (InputStream in = SoundLibrary.class.getResourceAsStream("/assets/soundswap/defaults/" + folder + "/index.txt")) {
			if (in == null) return List.of();
			return new String(in.readAllBytes(), StandardCharsets.UTF_8).lines().map(String::trim).filter(l -> !l.isEmpty()).toList();
		} catch (IOException e) {
			return List.of();
		}
	}

	private static void extract(String folder, String name, Path targetDir) {
		Path target = targetDir.resolve(name);
		if (Files.exists(target)) return;
		try (InputStream in = SoundLibrary.class.getResourceAsStream("/assets/soundswap/defaults/" + folder + "/" + name)) {
			if (in != null) Files.copy(in, target);
		} catch (IOException e) {
			SoundSwap.LOGGER.warn("Could not extract default sound {}", name, e);
		}
	}

	/** Opens the folder in Explorer / Finder / the file manager. */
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
			SoundSwap.LOGGER.warn("Could not open folder", e);
		}
	}

	private SoundLibrary() {
	}
}
