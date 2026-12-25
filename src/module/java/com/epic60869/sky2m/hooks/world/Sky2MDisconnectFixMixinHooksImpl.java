package com.epic60869.sky2m.hooks.world;

import com.epic60869.sky2m.core.hook.world.Sky2MDisconnectFixMixinHooks;
import com.epic60869.sky2m.features.qol.VisualTweaks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.network.syncher.SynchedEntityData;

import java.util.List;

/** Misc > Visual Tweaks > Disconnect Fix. Ported from NoFrills (WhatYouThing/NoFrills, ClientPacketListenerMixin). */
public final class Sky2MDisconnectFixMixinHooksImpl implements Sky2MDisconnectFixMixinHooks {
    @Override
    public void guardEntityData(SynchedEntityData data, List<SynchedEntityData.DataValue<?>> values, Operation<Void> original) {
        if (!VisualTweaks.disconnectFix()) {
            original.call(data, values);
            return;
        }
        try {
            original.call(data, values);
        } catch (Exception e) {
            System.err.println("[Sky2M] Disconnect Fix skipped a corrupted entity data packet: " + e);
        }
    }
}
