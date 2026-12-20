package com.soundswap.client;

import java.nio.file.Path;

import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundSource;

import com.soundswap.SoundSwap;

/** Plays individual sounds (events and test buttons). */
public final class SoundPlayer {
	private static SwapSoundInstance testInstance;
	private static ControlledStream testStream;

	/** Plays an effect from the sounds folder. */
	public static void playEffect(String fileName, float volume) {
		Path p = SoundLibrary.resolve(false, fileName);
		if (p == null) return;
		try {
			ControlledStream s = new ControlledStream(AudioFiles.open(p));
			Minecraft.getInstance().getSoundManager().play(new SwapSoundInstance(SoundSource.MASTER, s, volume));
		} catch (Exception e) {
			SoundSwap.LOGGER.warn("Could not play {}: {}", fileName, e.toString());
		}
	}

	/** Test playback from the menu. A new test stops the previous one. */
	public static void test(boolean music, String fileName, float volume) {
		stopTest();
		Path p = SoundLibrary.resolve(music, fileName);
		if (p == null) return;
		try {
			testStream = new ControlledStream(AudioFiles.open(p));
			testInstance = new SwapSoundInstance(SoundSource.MASTER, testStream, volume);
			Minecraft.getInstance().getSoundManager().play(testInstance);
		} catch (Exception e) {
			SoundSwap.LOGGER.warn("Could not play {}: {}", fileName, e.toString());
			testInstance = null;
			testStream = null;
		}
	}

	public static void stopTest() {
		if (testInstance != null) {
			testStream.requestStop();
			Minecraft.getInstance().getSoundManager().stop(testInstance);
			testInstance = null;
			testStream = null;
		}
	}

	private SoundPlayer() {
	}
}
