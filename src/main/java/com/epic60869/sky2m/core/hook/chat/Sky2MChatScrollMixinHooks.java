package com.epic60869.sky2m.core.hook.chat;

import com.epic60869.sky2m.core.hook.HookSlot;

public interface Sky2MChatScrollMixinHooks {
    HookSlot<Sky2MChatScrollMixinHooks> SLOT = HookSlot.of(new Sky2MChatScrollMixinHooks() {});

    /** Chat > Keep Chat Scroll Position. */
    default boolean enabled() {
        return false;
    }
}
