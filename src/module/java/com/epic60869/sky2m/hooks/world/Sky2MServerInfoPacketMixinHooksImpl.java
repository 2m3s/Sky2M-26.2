// Ported from Skysoft (https://github.com/Akinsoft/Skysoft), mixin/ServerInfoPacketMixin.java, LGPL-3.0.
package com.epic60869.sky2m.hooks.world;

import com.epic60869.sky2m.core.hook.world.Sky2MServerInfoPacketMixinHooks;
import com.epic60869.sky2m.features.misc.system.ServerInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.network.protocol.ping.ClientboundPongResponsePacket;

public final class Sky2MServerInfoPacketMixinHooksImpl implements Sky2MServerInfoPacketMixinHooks {
    @Override
    public void recordServerTime(ClientboundSetTimePacket packet, long receivedAt) {
        ServerInfo.onServerTime(packet.gameTime(), receivedAt);
    }

    @Override
    public void recordPong(ClientboundPongResponsePacket packet, long receivedAt) {
        Minecraft.getInstance().execute(() -> ServerInfo.onPong(packet.time(), receivedAt));
    }
}
