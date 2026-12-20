package com.soundswap.client;

/** The events you can attach your own sound to. */
public enum EventType {
	SHIELD_DISABLED("Shield disabled", "shield_crack.wav", true, true),
	TOTEM_POP("Totem pop", "totem_pop.wav", true, true),
	KILL_PLAYER("Kill (player)", "kill_ding.wav", true, false),
	KILL_MOB("Kill (mob)", "kill_ding.wav", false, false),
	YOU_DIED("You die", "died_sad.wav", true, false),
	CRYSTAL_HIT("Crystal hit", "crystal_hit.wav", false, false),
	HIT_LANDED("Hit (you strike)", "hit_tick.wav", false, false);

	public final String label;
	public final String defaultSound;
	public final boolean defaultEnabled;
	/** true = the original Minecraft sound is replaced (otherwise your sound plays on top of it). */
	public final boolean replacesVanilla;

	EventType(String label, String defaultSound, boolean defaultEnabled, boolean replacesVanilla) {
		this.label = label;
		this.defaultSound = defaultSound;
		this.defaultEnabled = defaultEnabled;
		this.replacesVanilla = replacesVanilla;
	}
}
