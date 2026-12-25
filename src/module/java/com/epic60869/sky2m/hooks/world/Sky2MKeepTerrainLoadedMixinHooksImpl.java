// Ported from Skysoft (https://github.com/Akinsoft/Skysoft), mixin/KeepTerrainLoadedPacketMixin.java, LGPL-3.0.
package com.epic60869.sky2m.hooks.world;

import com.epic60869.sky2m.core.hook.world.Sky2MKeepTerrainLoadedMixinHooks;
import com.epic60869.sky2m.features.misc.system.KeepTerrainLoaded;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.protocol.game.ClientboundForgetLevelChunkPacket;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keep Terrain Loaded: keep chunks the server unloads, and save the ones it sends. */
public final class Sky2MKeepTerrainLoadedMixinHooksImpl implements Sky2MKeepTerrainLoadedMixinHooks {
    @Override
    public void keepTerrain(ClientLevel level, ClientboundForgetLevelChunkPacket packet, CallbackInfo ci) {
        try {
            if (KeepTerrainLoaded.didRetain(level, packet.pos())) ci.cancel();
        } catch (Exception e) {
            System.err.println("[Sky2M] Keep Terrain Loaded: " + e);
        }
    }

    @Override
    public void cacheTerrain(ClientLevel level, ClientboundLevelChunkWithLightPacket packet) {
        try {
            KeepTerrainLoaded.onServerChunk(level, packet);
        } catch (Exception e) {
            System.err.println("[Sky2M] Keep Terrain Loaded: " + e);
        }
    }
}
