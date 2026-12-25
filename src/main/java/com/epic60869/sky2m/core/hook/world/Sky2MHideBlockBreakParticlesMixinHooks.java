package com.epic60869.sky2m.core.hook.world;

import com.epic60869.sky2m.core.hook.HookSlot;

public interface Sky2MHideBlockBreakParticlesMixinHooks {
    HookSlot<Sky2MHideBlockBreakParticlesMixinHooks> SLOT = HookSlot.of(new Sky2MHideBlockBreakParticlesMixinHooks() {});

    default boolean hide() {
        return false;
    }
}
