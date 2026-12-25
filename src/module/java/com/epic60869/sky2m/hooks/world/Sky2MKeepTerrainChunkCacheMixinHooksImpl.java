// Ported from Skysoft (https://github.com/Akinsoft/Skysoft), mixin/KeepTerrainLoadedClientChunkCacheMixin.java, LGPL-3.0.
package com.epic60869.sky2m.hooks.world;

import com.epic60869.sky2m.core.hook.world.Sky2MKeepTerrainChunkCacheMixinHooks;
import com.epic60869.sky2m.features.misc.system.KeepTerrainLoaded;
import net.minecraft.client.multiplayer.ClientChunkCache;

public final class Sky2MKeepTerrainChunkCacheMixinHooksImpl implements Sky2MKeepTerrainChunkCacheMixinHooks {
    @Override
    public int expandTerrainCache(ClientChunkCache cache, int viewDistance) {
        int distance = viewDistance;
        try {
            distance = KeepTerrainLoaded.storageViewDistance(viewDistance);
        } catch (Exception ignored) {
        }
        try {
            KeepTerrainLoaded.beforeResize(cache, distance);
        } catch (Exception e) {
            System.err.println("[Sky2M] Keep Terrain Loaded: " + e);
        }
        return distance;
    }

    @Override
    public void trackCenter(ClientChunkCache cache, int x, int z) {
        KeepTerrainLoaded.onViewCenter(cache, x, z);
    }
}
