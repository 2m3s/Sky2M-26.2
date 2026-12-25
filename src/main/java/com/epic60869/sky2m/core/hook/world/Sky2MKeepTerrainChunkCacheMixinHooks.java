package com.epic60869.sky2m.core.hook.world;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.multiplayer.ClientChunkCache;

public interface Sky2MKeepTerrainChunkCacheMixinHooks {
    HookSlot<Sky2MKeepTerrainChunkCacheMixinHooks> SLOT = HookSlot.of(new Sky2MKeepTerrainChunkCacheMixinHooks() {});

    default int expandTerrainCache(ClientChunkCache cache, int viewDistance) {
        return viewDistance;
    }

    default void trackCenter(ClientChunkCache cache, int x, int z) {}
}
