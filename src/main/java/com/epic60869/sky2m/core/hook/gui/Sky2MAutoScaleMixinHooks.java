package com.epic60869.sky2m.core.hook.gui;

import com.epic60869.sky2m.core.hook.HookSlot;

public interface Sky2MAutoScaleMixinHooks {
    HookSlot<Sky2MAutoScaleMixinHooks> SLOT = HookSlot.of(new Sky2MAutoScaleMixinHooks() {});

    /** GUI scale Auto: the scale Minecraft picked, maybe one step smaller. */
    default int autoScale(int scale) {
        return scale;
    }
}
