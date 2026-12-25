// Ported from Skysoft (https://github.com/Akinsoft/Skysoft), mixin/KeepTerrainLoadedClientChunkCacheMixin.java, LGPL-3.0.
package com.epic60869.sky2m.mixin.world;

import com.epic60869.sky2m.core.hook.world.Sky2MKeepTerrainChunkCacheMixinHooks;
import net.minecraft.client.multiplayer.ClientChunkCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Keep Terrain Loaded: the client's chunk storage reaches your render distance, not just the server's. When the storage
 * shrinks, vanilla forgets the chunks that no longer fit without unloading them, so they're dropped properly first
 * (otherwise Sodium keeps drawing them after their buffers are gone and the game crashes).
 */
@Mixin(ClientChunkCache.class)
public abstract class Sky2MKeepTerrainChunkCacheMixin {
    @ModifyVariable(method = "updateViewRadius", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int sky2m$expandTerrainCache(int viewDistance) {
        return Sky2MKeepTerrainChunkCacheMixinHooks.SLOT.get().expandTerrainCache((ClientChunkCache) (Object) this, viewDistance);
    }

    @Inject(method = "updateViewCenter", at = @At("TAIL"))
    private void sky2m$trackCenter(int x, int z, CallbackInfo ci) {
        Sky2MKeepTerrainChunkCacheMixinHooks.SLOT.get().trackCenter((ClientChunkCache) (Object) this, x, z);
    }
}
