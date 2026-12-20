package com.soundswap.client;

import java.util.concurrent.CompletableFuture;

import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;

import com.soundswap.SoundSwap;

/** Een geluid dat zijn audio uit een eigen stream haalt (via de Fabric Sound API). */
public final class SwapSoundInstance extends AbstractSoundInstance {
	private final AudioStream stream;
	private volatile float vol;

	public SwapSoundInstance(SoundSource source, AudioStream stream, float volume) {
		super(SoundSwap.id("custom"), source, SoundInstance.createUnseededRandom());
		this.stream = stream;
		this.vol = volume;
	}

	public void setVolume(float volume) {
		this.vol = volume;
	}

	@Override
	public float getVolume() {
		return vol;
	}

	@Override
	public boolean isRelative() {
		return true;
	}

	@Override
	public SoundInstance.Attenuation getAttenuation() {
		return SoundInstance.Attenuation.NONE;
	}

	@Override
	public CompletableFuture<AudioStream> getAudioStream(SoundBufferLibrary loader, Identifier id, boolean repeatInstantly) {
		return CompletableFuture.completedFuture(stream);
	}
}
