package com.epic60869.sky2m.core.hook.world;

import com.epic60869.sky2m.core.hook.HookSlot;

public interface Sky2MMouseHandlerMixinHooks {
    HookSlot<Sky2MMouseHandlerMixinHooks> SLOT = HookSlot.of(new Sky2MMouseHandlerMixinHooks() {});

    /** true = the camera turns (vanilla). */
    default boolean mouseLock() {
        return true;
    }
}
