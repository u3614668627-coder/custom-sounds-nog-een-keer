package com.soundswap.client;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.TargetDataLine;

import com.soundswap.SoundSwap;

/** Neemt je stem op via de microfoon en bewaart het als .wav in de sounds-map. */
public final class MicRecorder {
	private static final AudioFormat FORMAT = new AudioFormat(44100f, 16, 1, true, false);
	private static final long MAX_MILLIS = 120_000;

	private static volatile boolean recording;
	private static TargetDataLine line;
	private static Thread thread;
	private static ByteArrayOutputStream buffer;
	private static long startMillis;

	public static boolean isRecording() {
		return recording;
	}

	public static int seconds() {
		return recording ? (int) ((System.currentTimeMillis() - startMillis) / 1000) : 0;
	}

	/** Start de opname. Geeft null als het gelukt is, anders een foutmelding. */
	public static synchronized String start() {
		if (recording) return null;
		try {
			line = AudioSystem.getTargetDataLine(FORMAT);
			line.open(FORMAT);
			line.start();
		} catch (Exception e) {
			line = null;
			return "Geen microfoon beschikbaar (of geen toestemming): " + e.getMessage();
		}
		buffer = new ByteArrayOutputStream();
		startMillis = System.currentTimeMillis();
		recording = true;
		final TargetDataLine l = line;
		final ByteArrayOutputStream out = buffer;
		thread = new Thread(() -> {
			byte[] b = new byte[4096];
			while (recording && System.currentTimeMillis() - startMillis < MAX_MILLIS) {
				int n = l.read(b, 0, b.length);
				if (n > 0) {
					synchronized (out) {
						out.write(b, 0, n);
					}
				}
			}
		}, "SoundSwap-Mic");
		thread.setDaemon(true);
		thread.start();
		return null;
	}

	/** Stopt de opname en slaat die op. Geeft de bestandsnaam terug, of null als er niets te bewaren was. */
	public static synchronized String stop() {
		if (!recording && line == null) return null;
		recording = false;
		try {
			if (thread != null) thread.join(500);
		} catch (InterruptedException ignored) {
			Thread.currentThread().interrupt();
		}
		if (line != null) {
			line.stop();
			line.close();
			line = null;
		}
		byte[] data;
		synchronized (buffer) {
			data = buffer.toByteArray();
		}
		if (data.length < 4000) return null; // minder dan ~0,05 sec
		try {
			Files.createDirectories(SoundLibrary.dir(false));
			String name = "opname_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".wav";
			Path target = SoundLibrary.dir(false).resolve(name);
			AudioInputStream ais = new AudioInputStream(new ByteArrayInputStream(data), FORMAT, data.length / 2);
			AudioSystem.write(ais, AudioFileFormat.Type.WAVE, target.toFile());
			return name;
		} catch (Exception e) {
			SoundSwap.LOGGER.warn("Kon opname niet opslaan", e);
			return null;
		}
	}

	private MicRecorder() {
	}
}
