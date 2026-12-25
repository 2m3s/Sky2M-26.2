package com.epic60869.sky2m.core.hook.world;

import com.epic60869.sky2m.core.hook.HookSlot;

public interface Sky2MHideExplosionsMixinHooks {
    HookSlot<Sky2MHideExplosionsMixinHooks> SLOT = HookSlot.of(new Sky2MHideExplosionsMixinHooks() {});

    default boolean hide() {
        return false;
    }
}
