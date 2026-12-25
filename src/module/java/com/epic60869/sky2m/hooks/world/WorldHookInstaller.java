package com.epic60869.sky2m.hooks.world;

import com.epic60869.sky2m.core.hook.world.Sky2MDisconnectFixMixinHooks;
import com.epic60869.sky2m.core.hook.world.Sky2MDropMixinHooks;
import com.epic60869.sky2m.core.hook.world.Sky2MEntityUseMixinHooks;
import com.epic60869.sky2m.core.hook.world.Sky2MFishingHookMixinHooks;
import com.epic60869.sky2m.core.hook.world.Sky2MFloor7PacketsMixinHooks;
import com.epic60869.sky2m.core.hook.world.Sky2MGardenKeybindsMixinHooks;
import com.epic60869.sky2m.core.hook.world.Sky2MHideBlockBreakParticlesMixinHooks;
import com.epic60869.sky2m.core.hook.world.Sky2MHideExplosionsMixinHooks;
import com.epic60869.sky2m.core.hook.world.Sky2MHideFireballsMixinHooks;
import com.epic60869.sky2m.core.hook.world.Sky2MKeepTerrainChunkCacheMixinHooks;
import com.epic60869.sky2m.core.hook.world.Sky2MKeepTerrainLoadedMixinHooks;
import com.epic60869.sky2m.core.hook.world.Sky2MMageBeamMixinHooks;
import com.epic60869.sky2m.core.hook.world.Sky2MMiningBlocksMixinHooks;
import com.epic60869.sky2m.core.hook.world.Sky2MMouseHandlerMixinHooks;
import com.epic60869.sky2m.core.hook.world.Sky2MPestSoundMixinHooks;
import com.epic60869.sky2m.core.hook.world.Sky2MServerInfoPacketMixinHooks;
import com.epic60869.sky2m.core.hook.world.Sky2MSlayerPacketsMixinHooks;
import com.epic60869.sky2m.core.hook.world.Sky2MToggleSprintMixinHooks;
import com.epic60869.sky2m.core.hook.world.Sky2MWitherDragonsMixinHooks;

/** Fills every hook slot of the world mixins (packets, sounds, particles, entity rendering, input). */
public final class WorldHookInstaller {
    private WorldHookInstaller() {}

    public static void install() {
        Sky2MDisconnectFixMixinHooks.SLOT.set(new Sky2MDisconnectFixMixinHooksImpl());
        Sky2MDropMixinHooks.SLOT.set(new Sky2MDropMixinHooksImpl());
        Sky2MEntityUseMixinHooks.SLOT.set(new Sky2MEntityUseMixinHooksImpl());
        Sky2MFishingHookMixinHooks.SLOT.set(new Sky2MFishingHookMixinHooksImpl());
        Sky2MFloor7PacketsMixinHooks.SLOT.set(new Sky2MFloor7PacketsMixinHooksImpl());
        Sky2MGardenKeybindsMixinHooks.SLOT.set(new Sky2MGardenKeybindsMixinHooksImpl());
        Sky2MHideBlockBreakParticlesMixinHooks.SLOT.set(new Sky2MHideBlockBreakParticlesMixinHooksImpl());
        Sky2MHideExplosionsMixinHooks.SLOT.set(new Sky2MHideExplosionsMixinHooksImpl());
        Sky2MHideFireballsMixinHooks.SLOT.set(new Sky2MHideFireballsMixinHooksImpl());
        Sky2MKeepTerrainChunkCacheMixinHooks.SLOT.set(new Sky2MKeepTerrainChunkCacheMixinHooksImpl());
        Sky2MKeepTerrainLoadedMixinHooks.SLOT.set(new Sky2MKeepTerrainLoadedMixinHooksImpl());
        Sky2MMageBeamMixinHooks.SLOT.set(new Sky2MMageBeamMixinHooksImpl());
        Sky2MMiningBlocksMixinHooks.SLOT.set(new Sky2MMiningBlocksMixinHooksImpl());
        Sky2MMouseHandlerMixinHooks.SLOT.set(new Sky2MMouseHandlerMixinHooksImpl());
        Sky2MPestSoundMixinHooks.SLOT.set(new Sky2MPestSoundMixinHooksImpl());
        Sky2MServerInfoPacketMixinHooks.SLOT.set(new Sky2MServerInfoPacketMixinHooksImpl());
        Sky2MSlayerPacketsMixinHooks.SLOT.set(new Sky2MSlayerPacketsMixinHooksImpl());
        Sky2MToggleSprintMixinHooks.SLOT.set(new Sky2MToggleSprintMixinHooksImpl());
        Sky2MWitherDragonsMixinHooks.SLOT.set(new Sky2MWitherDragonsMixinHooksImpl());
    }
}
