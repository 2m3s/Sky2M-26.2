package com.epic60869.sky2m.sim.roomsim.mixin;

import com.epic60869.sky2m.core.hook.sim.SimHypixelPacketMixinHooks;

import io.netty.channel.ChannelFutureListener;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Keeps the Hypixel Mod API's packets ({@code hypixel:party_info} and the rest) off a Dungeon Sim party connection.
 *
 * <p>Joining a party straight from Hypixel, the Hypixel Mod API mod sends its requests again on the new connection.
 * The host's server cannot decode them (the mod only writes the serverbound side) and drops the guest with
 * "Failed to decode packet 'serverbound/minecraft:custom_payload' (hypixel:party_info)". Nobody in a sim party
 * answers them anyway, so they are not sent there.
 */
@Mixin(Connection.class)
public abstract class SimHypixelPacketMixin {

    @Inject(method = "send(Lnet/minecraft/network/protocol/Packet;Lio/netty/channel/ChannelFutureListener;Z)V",
            at = @At("HEAD"), cancellable = true)
    private void sky2m$dropHypixelPackets(Packet<?> packet, ChannelFutureListener listener, boolean flush,
            CallbackInfo ci) {
        SimHypixelPacketMixinHooks.SLOT.get().dropHypixelPackets(packet, ci);
    }
}
