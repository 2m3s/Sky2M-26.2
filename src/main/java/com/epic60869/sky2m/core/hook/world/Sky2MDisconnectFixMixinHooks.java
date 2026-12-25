package com.epic60869.sky2m.core.hook.world;

import com.epic60869.sky2m.core.hook.HookSlot;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.network.syncher.SynchedEntityData;

import java.util.List;

public interface Sky2MDisconnectFixMixinHooks {
    HookSlot<Sky2MDisconnectFixMixinHooks> SLOT = HookSlot.of(new Sky2MDisconnectFixMixinHooks() {});

    default void guardEntityData(SynchedEntityData data, List<SynchedEntityData.DataValue<?>> values, Operation<Void> original) {
        original.call(data, values);
    }
}
