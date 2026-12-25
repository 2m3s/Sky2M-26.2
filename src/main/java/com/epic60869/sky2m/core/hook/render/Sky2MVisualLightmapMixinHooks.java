package com.epic60869.sky2m.core.hook.render;

import com.epic60869.sky2m.core.hook.HookSlot;

/** Visual Tweaks > Fullbright (Sky2MVisualLightmapMixin). */
public interface Sky2MVisualLightmapMixinHooks {
    HookSlot<Sky2MVisualLightmapMixinHooks> SLOT = HookSlot.of(new Sky2MVisualLightmapMixinHooks() {});

    default boolean ambientLight() {
        return false;
    }

    default boolean gammaLight() {
        return false;
    }
}
