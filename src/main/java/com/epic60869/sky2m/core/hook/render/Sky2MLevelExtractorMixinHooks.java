package com.epic60869.sky2m.core.hook.render;

import com.epic60869.sky2m.core.hook.HookSlot;

/** Sky2M's world renderers, once per frame (Sky2MLevelExtractorMixin). */
public interface Sky2MLevelExtractorMixinHooks {
    HookSlot<Sky2MLevelExtractorMixinHooks> SLOT = HookSlot.of(new Sky2MLevelExtractorMixinHooks() {});

    /** Runs while the frame's main-thread gizmo collection is open. */
    default void renderFrame() {}
}
