package com.soundswap.client;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;

/** Detects events (shield disabled, totem pop, kills, your own death) and plays your sound. */
public final class EventHandler {
	private static final byte STATUS_DEATH = 3;
	private static final byte STATUS_SHIELD_BREAK = 30;
	private static final byte STATUS_TOTEM = 35;

	/** How many ticks after your last hit a death still counts as your kill (100 = 5 seconds). */
	private static final int KILL_WINDOW_TICKS = 100;

	private static int lastAttackedId = -1;
	private static long lastAttackTime = -10_000;
	private static long lastPlayerKillTime = -10_000;

	/** Called when you hit an entity. */
	public static void onAttack(Entity target) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null) return;
		lastAttackedId = target.getId();
		lastAttackTime = mc.level.getGameTime();
		if (target instanceof EndCrystal) {
			trigger(EventType.CRYSTAL_HIT, null);
		} else if (target instanceof LivingEntity) {
			trigger(EventType.HIT_LANDED, null);
		}
	}

	/** Called for every "entity event" packet from the server. */
	public static void onEntityEvent(Entity entity, byte event) {
		Minecraft mc = Minecraft.getInstance();
		if (entity == null || mc.player == null || mc.level == null) return;

		switch (event) {
			case STATUS_SHIELD_BREAK -> trigger(EventType.SHIELD_DISABLED, entity);
			case STATUS_TOTEM -> trigger(EventType.TOTEM_POP, entity);
			case STATUS_DEATH -> {
				if (!(entity instanceof LivingEntity)) return;
				long now = mc.level.getGameTime();
				if (entity == mc.player) {
					trigger(EventType.YOU_DIED, null);
				} else if (entity.getId() == lastAttackedId && now - lastAttackTime <= KILL_WINDOW_TICKS) {
					lastAttackedId = -1;
					if (entity instanceof Player) {
						lastPlayerKillTime = now;
						trigger(EventType.KILL_PLAYER, null);
					} else {
						trigger(EventType.KILL_MOB, null);
					}
				}
			}
			default -> {
			}
		}
	}

	/**
	 * Kills that were not made with a melee hit (arrow, crystal, anchor...) are recognized by the
	 * death message in chat: "X was blown up by YOU".
	 */
	public static void onGameMessage(Component message, boolean overlay) {
		if (overlay) return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null) return;
		if (!(message.getContents() instanceof TranslatableContents tc)) return;
		if (!tc.getKey().startsWith("death.")) return;

		Object[] args = tc.getArgs();
		if (args.length < 2) return;
		String me = mc.player.getName().getString();
		if (me.isEmpty() || asString(args[0]).contains(me)) return; // you are the victim yourself

		boolean mine = false;
		for (int i = 1; i < args.length; i++) {
			if (asString(args[i]).contains(me)) mine = true;
		}
		if (!mine) return;

		long now = mc.level.getGameTime();
		if (now - lastPlayerKillTime < 40) return; // already played through the hit detection
		lastPlayerKillTime = now;
		trigger(EventType.KILL_PLAYER, null);
	}

	private static String asString(Object o) {
		return o instanceof Component c ? c.getString() : String.valueOf(o);
	}

	/** Plays the sound for this event, with distance falloff for events caused by other players. */
	private static void trigger(EventType type, Entity source) {
		Minecraft mc = Minecraft.getInstance();
		SwapConfig.EventSetting s = SwapConfig.get().event(type);
		if (!s.enabled || !s.hasSound()) return;

		float volume = s.volume;
		if (source != null && source != mc.player) {
			float range = Math.max(1f, SwapConfig.get().hearRange);
			float dist = mc.player.distanceTo(source);
			if (dist >= range) return;
			volume *= (1f - dist / range) * SwapConfig.get().othersVolume;
		}
		String file = s.pick();
		if (!file.isEmpty()) SoundPlayer.playEffect(file, volume);
	}

	private EventHandler() {
	}
}
