package com.soundswap.client;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Path;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.UnsupportedAudioFileException;

import org.lwjgl.BufferUtils;

import net.minecraft.client.sounds.AudioStream;

/** Leest een .wav-bestand (mono/stereo) en levert 16-bit PCM aan Minecraft's geluidsengine. */
final class WavStream implements AudioStream {
	private final AudioInputStream in;
	private final AudioFormat format;
	private final int frameSize;

	WavStream(Path path) throws IOException {
		AudioInputStream raw = null;
		try {
			raw = AudioSystem.getAudioInputStream(path.toFile());
			AudioFormat src = raw.getFormat();
			int ch = src.getChannels();
			if (ch < 1 || ch > 2) {
				throw new IOException("Alleen mono of stereo wordt ondersteund");
			}
			float rate = src.getSampleRate() > 0 ? src.getSampleRate() : 44100f;
			AudioFormat target = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED, rate, 16, ch, ch * 2, rate, false);
			this.in = AudioSystem.getAudioInputStream(target, raw);
			this.format = target;
			this.frameSize = ch * 2;
		} catch (UnsupportedAudioFileException | IllegalArgumentException e) {
			if (raw != null) {
				try {
					raw.close();
				} catch (IOException ignored) {
				}
			}
			throw new IOException("Dit WAV-formaat wordt niet ondersteund: " + e.getMessage(), e);
		}
	}

	@Override
	public AudioFormat getFormat() {
		return format;
	}

	@Override
	public ByteBuffer read(int capacity) {
		int size = capacity - (capacity % frameSize);
		if (size <= 0) size = frameSize;
		byte[] tmp = new byte[size];
		int filled = 0;
		try {
			while (filled < size) {
				int n = in.read(tmp, filled, size - filled);
				if (n < 0) break;
				filled += n;
			}
		} catch (Exception ignored) {
			// stream is kapot of gesloten: behandel als einde
		}
		filled -= filled % frameSize;
		ByteBuffer buf = BufferUtils.createByteBuffer(filled);
		buf.put(tmp, 0, filled);
		buf.flip();
		return buf;
	}

	@Override
	public void close() {
		try {
			in.close();
		} catch (Exception ignored) {
		}
	}
}
