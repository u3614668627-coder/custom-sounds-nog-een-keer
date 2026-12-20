package com.soundswap.client;

import java.nio.ByteBuffer;

import javax.sound.sampled.AudioFormat;

import org.lwjgl.BufferUtils;

import net.minecraft.client.sounds.AudioStream;

/** Omhult een AudioStream zodat we kunnen stoppen en weten wanneer het geluid klaar is. */
public final class ControlledStream implements AudioStream {
	private final AudioStream inner;
	private volatile boolean stopRequested;
	private volatile boolean closed;

	public ControlledStream(AudioStream inner) {
		this.inner = inner;
	}

	public void requestStop() {
		stopRequested = true;
	}

	public boolean isClosed() {
		return closed;
	}

	@Override
	public AudioFormat getFormat() {
		return inner.getFormat();
	}

	@Override
	public ByteBuffer read(int capacity) {
		if (stopRequested) return BufferUtils.createByteBuffer(0);
		try {
			return inner.read(capacity);
		} catch (Exception e) {
			return BufferUtils.createByteBuffer(0);
		}
	}

	@Override
	public void close() {
		closed = true;
		try {
			inner.close();
		} catch (Exception ignored) {
		}
	}
}
