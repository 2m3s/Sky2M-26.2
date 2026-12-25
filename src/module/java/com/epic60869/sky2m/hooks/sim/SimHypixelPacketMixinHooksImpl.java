package com.epic60869.sky2m.hooks.sim;

import com.epic60869.sky2m.core.hook.sim.SimHypixelPacketMixinHooks;
import com.epic60869.sky2m.sim.relay.SimRelay;
import com.epic60869.sky2m.sim.roomsim.SimState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public final class SimHypixelPacketMixinHooksImpl implements SimHypixelPacketMixinHooks {
    @Override
    public void dropHypixelPackets(Packet<?> packet, CallbackInfo ci) {
        if (packet instanceof ServerboundCustomPayloadPacket custom
                && "hypixel".equals(custom.payload().type().id().getNamespace()) && toSimParty()) {
            ci.cancel();
        }
    }

    private static boolean toSimParty() {
        Minecraft mc = Minecraft.getInstance();
        ServerData server = mc.getCurrentServer();
        return SimRelay.isJoined() || SimState.isGuest(mc)
                || server != null && "Dungeon Sim party".equals(server.name);
    }
}
