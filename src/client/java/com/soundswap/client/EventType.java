package com.soundswap.client;

/** De gebeurtenissen waar je een eigen geluid aan kunt hangen. */
public enum EventType {
	SHIELD_DISABLED("Shield disabled", "shield_crack.wav", true, true),
	TOTEM_POP("Totem pop", "totem_pop.wav", true, true),
	KILL_PLAYER("Kill (speler)", "kill_ding.wav", true, false),
	KILL_MOB("Kill (mob)", "kill_ding.wav", false, false),
	YOU_DIED("Jij gaat dood", "died_sad.wav", true, false),
	CRYSTAL_HIT("Crystal hit", "crystal_hit.wav", false, false),
	HIT_LANDED("Hit (jij slaat)", "hit_tick.wav", false, false);

	public final String label;
	public final String defaultSound;
	public final boolean defaultEnabled;
	/** true = het originele Minecraft-geluid wordt vervangen (anders komt jouw geluid erbovenop). */
	public final boolean replacesVanilla;

	EventType(String label, String defaultSound, boolean defaultEnabled, boolean replacesVanilla) {
		this.label = label;
		this.defaultSound = defaultSound;
		this.defaultEnabled = defaultEnabled;
		this.replacesVanilla = replacesVanilla;
	}
}
