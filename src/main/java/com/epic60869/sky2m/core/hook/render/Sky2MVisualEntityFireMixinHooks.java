package com.epic60869.sky2m.core.hook.render;

import com.epic60869.sky2m.core.hook.HookSlot;

/** Visual Tweaks > Hide Entity Fire (Sky2MVisualEntityFireMixin). */
public interface Sky2MVisualEntityFireMixinHooks {
    HookSlot<Sky2MVisualEntityFireMixinHooks> SLOT = HookSlot.of(new Sky2MVisualEntityFireMixinHooks() {});

    default boolean hideEntityFire() {
        return false;
    }
}
