package com.soundswap.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;

import com.soundswap.client.SoundFilter;

@Mixin(SoundEngine.class)
public abstract class SoundEngineMixin {
	/** Onderdrukt originele geluiden die jij door een eigen geluid hebt vervangen. */
	@Inject(
			method = "play(Lnet/minecraft/client/resources/sounds/SoundInstance;)Lnet/minecraft/client/sounds/SoundEngine$PlayResult;",
			at = @At("HEAD"),
			cancellable = true
	)
	private void soundswap$filter(SoundInstance sound, CallbackInfoReturnable<SoundEngine.PlayResult> cir) {
		if (SoundFilter.shouldBlock(sound)) {
			SoundEngine.PlayResult result = SoundFilter.notStarted();
			if (result != null) {
				cir.setReturnValue(result);
			}
		}
	}
}
