package com.epic60869.sky2m.core.hook.world;

import com.epic60869.sky2m.core.hook.HookSlot;

public interface Sky2MToggleSprintMixinHooks {
    HookSlot<Sky2MToggleSprintMixinHooks> SLOT = HookSlot.of(new Sky2MToggleSprintMixinHooks() {});

    default boolean toggleSprint(boolean original) {
        return original;
    }
}
