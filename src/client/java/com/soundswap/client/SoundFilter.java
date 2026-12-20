package com.soundswap.client;

import java.lang.reflect.Method;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;

/** Beslist welke originele Minecraft-geluiden onderdrukt worden omdat jij ze vervangen hebt. */
public final class SoundFilter {
	private static Method idGetter;
	private static boolean idLookupDone;
	private static SoundEngine.PlayResult notStarted;
	private static boolean notStartedLookupDone;

	public static boolean shouldBlock(SoundInstance sound) {
		if (sound instanceof SwapSoundInstance) return false;
		SwapConfig cfg = SwapConfig.get();

		// Vanilla muziek dempen zolang jouw soundtracks spelen.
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
		return s.enabled && SoundLibrary.exists(false, s.sound);
	}

	/** De "niet gestart"-waarde van de sound engine (null als die niet gevonden wordt: dan blokkeren we niets). */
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
	 * Haalt het sound-id (bv. "minecraft:item.totem.use") uit een SoundInstance. We zoeken de methode op
	 * return-type, zodat dit niet stukgaat als Mojang de methodenaam wijzigt.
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
