package com.epic60869.sky2m.core.hook.render;

import com.epic60869.sky2m.core.hook.HookSlot;

/** Visual Tweaks > Remove Fog / Fog Distance (Sky2MVisualFogMixin). */
public interface Sky2MVisualFogMixinHooks {
    HookSlot<Sky2MVisualFogMixinHooks> SLOT = HookSlot.of(new Sky2MVisualFogMixinHooks() {});

    /** How far to push the fog out; 1 or less leaves it as it is. */
    default float fogFactor() {
        return 1f;
    }
}
