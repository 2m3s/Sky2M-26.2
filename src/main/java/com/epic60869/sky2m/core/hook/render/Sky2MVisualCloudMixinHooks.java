package com.epic60869.sky2m.core.hook.render;

import com.epic60869.sky2m.core.hook.HookSlot;

/** Visual Tweaks > Hide Clouds (Sky2MVisualCloudMixin). */
public interface Sky2MVisualCloudMixinHooks {
    HookSlot<Sky2MVisualCloudMixinHooks> SLOT = HookSlot.of(new Sky2MVisualCloudMixinHooks() {});

    default boolean hideClouds() {
        return false;
    }
}
