package com.epic60869.sky2m.core.hook.world;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.protocol.game.ClientboundForgetLevelChunkPacket;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public interface Sky2MKeepTerrainLoadedMixinHooks {
    HookSlot<Sky2MKeepTerrainLoadedMixinHooks> SLOT = HookSlot.of(new Sky2MKeepTerrainLoadedMixinHooks() {});

    default void keepTerrain(ClientLevel level, ClientboundForgetLevelChunkPacket packet, CallbackInfo ci) {}

    default void cacheTerrain(ClientLevel level, ClientboundLevelChunkWithLightPacket packet) {}
}
