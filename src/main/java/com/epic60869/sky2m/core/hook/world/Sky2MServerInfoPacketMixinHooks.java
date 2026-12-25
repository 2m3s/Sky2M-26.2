package com.epic60869.sky2m.core.hook.world;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.network.protocol.ping.ClientboundPongResponsePacket;

public interface Sky2MServerInfoPacketMixinHooks {
    HookSlot<Sky2MServerInfoPacketMixinHooks> SLOT = HookSlot.of(new Sky2MServerInfoPacketMixinHooks() {});

    default void recordServerTime(ClientboundSetTimePacket packet, long receivedAt) {}

    default void recordPong(ClientboundPongResponsePacket packet, long receivedAt) {}
}
