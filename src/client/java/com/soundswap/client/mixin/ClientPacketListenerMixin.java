package com.soundswap.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.world.entity.Entity;

import com.soundswap.client.EventHandler;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
	/** Catches all "entity events": death (3), shield disabled (30) and totem pop (35). */
	@Inject(method = "handleEntityEvent", at = @At("HEAD"))
	private void soundswap$onEntityEvent(ClientboundEntityEventPacket packet, CallbackInfo ci) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null) return;
		Entity entity = packet.getEntity(mc.level);
		if (entity != null) {
			EventHandler.onEntityEvent(entity, packet.getEventId());
		}
	}
}
