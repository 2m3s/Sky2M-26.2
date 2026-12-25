package com.epic60869.sky2m.core.hook.render;

import com.epic60869.sky2m.core.hook.HookSlot;

/** Visual Tweaks > Hide Fire Overlay (Sky2MVisualFireMixin). */
public interface Sky2MVisualFireMixinHooks {
    HookSlot<Sky2MVisualFireMixinHooks> SLOT = HookSlot.of(new Sky2MVisualFireMixinHooks() {});

    default boolean hideFireOverlay() {
        return false;
    }
}
