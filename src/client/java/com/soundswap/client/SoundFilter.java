package com.soundswap.client;

import java.lang.reflect.Method;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;

/** Decides which original Minecraft sounds are suppressed because you replaced them. */
public final class SoundFilter {
	private static Method idGetter;
	private static boolean idLookupDone;
	private static SoundEngine.PlayResult notStarted;
	private static boolean notStartedLookupDone;

	public static boolean shouldBlock(SoundInstance sound) {
		if (sound instanceof SwapSoundInstance) return false;
		SwapConfig cfg = SwapConfig.get();

		// Mute vanilla music while your soundtracks are playing.
		if (sound.getSource() == SoundSource.MUSIC) {
			return cfg.music.enabled && cfg.music.muteVanillaMusic && MusicPlayer.isActive();
		}

		String id = idOf(sound);
		if (id == null) return false;
		EventType type = switch (id) {
			case "minecraft:item.shield.break" -> EventType.SHIELD_DISABLED;
			case "minecraft:item.totem.use" -> EventType.TOTEM_POP;
			default -> null;
		};
		if (type == null) return false;
		SwapConfig.EventSetting s = cfg.event(type);
		return s.enabled && s.hasSound();
	}

	/** The "not started" value of the sound engine (null if it is not found: then we block nothing). */
	public static SoundEngine.PlayResult notStarted() {
		if (!notStartedLookupDone) {
			notStartedLookupDone = true;
			for (SoundEngine.PlayResult r : SoundEngine.PlayResult.values()) {
				if (r.name().equals("NOT_STARTED")) notStarted = r;
			}
		}
		return notStarted;
	}

	/**
	 * Gets the sound id (e.g. "minecraft:item.totem.use") from a SoundInstance. We look the method up by
	 * return type, so this does not break if Mojang renames the method.
	 */
	private static String idOf(SoundInstance s) {
		try {
			if (!idLookupDone) {
				idLookupDone = true;
				for (Method m : SoundInstance.class.getMethods()) {
					if (m.getParameterCount() == 0 && m.getReturnType() == Identifier.class) {
						idGetter = m;
						break;
					}
				}
			}
			if (idGetter == null) return null;
			Object o = idGetter.invoke(s);
			return o == null ? null : o.toString();
		} catch (Exception e) {
			return null;
		}
	}

	private SoundFilter() {
	}
}
