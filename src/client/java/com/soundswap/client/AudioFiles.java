package com.soundswap.client;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.JOrbisAudioStream;

/** Opent een .ogg of .wav bestand als Minecraft-AudioStream. */
public final class AudioFiles {
	public static AudioStream open(Path file) throws IOException {
		String n = file.getFileName().toString().toLowerCase(Locale.ROOT);
		if (n.endsWith(".ogg")) {
			return new JOrbisAudioStream(new BufferedInputStream(Files.newInputStream(file)));
		}
		if (n.endsWith(".wav")) {
			return new WavStream(file);
		}
		throw new IOException("Alleen .ogg en .wav worden ondersteund");
	}

	private AudioFiles() {
	}
}
