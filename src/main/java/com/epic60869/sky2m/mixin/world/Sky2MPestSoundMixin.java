package com.epic60869.sky2m.mixin.world;

import com.epic60869.sky2m.core.hook.world.Sky2MPestSoundMixinHooks;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Lets the Pest Spawn Sound setting keep, mute or replace Hypixel's pest spawn sound (SkyHanni's PestSpawnSound), and
 * mutes the nether portal sound of OVERFLOW! drops. Slayers > Wolf reads the Alpha Chiefs' sounds and can mute the Wolf Repellent.
 */
@Mixin(ClientPacketListener.class)
public abstract class Sky2MPestSoundMixin {
    @Inject(method = "handleSoundEvent", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/network/PacketProcessor;)V", shift = At.Shift.AFTER), cancellable = true)
    private void sky2m$onSound(ClientboundSoundPacket packet, CallbackInfo ci) {
        Sky2MPestSoundMixinHooks.SLOT.get().onSound(packet, ci);
    }

    /** Sounds played on an entity (you) rather than at a position. */
    @Inject(method = "handleSoundEntityEvent", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/network/PacketProcessor;)V", shift = At.Shift.AFTER), cancellable = true)
    private void sky2m$onEntitySound(ClientboundSoundEntityPacket packet, CallbackInfo ci) {
        Sky2MPestSoundMixinHooks.SLOT.get().onEntitySound(packet, ci);
    }
}
