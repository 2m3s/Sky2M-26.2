package com.epic60869.sky2m.core.hook.gui;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.gui.screens.Screen;

public interface Sky2MAutoScaleScreenMixinHooks {
    HookSlot<Sky2MAutoScaleScreenMixinHooks> SLOT = HookSlot.of(new Sky2MAutoScaleScreenMixinHooks() {});

    /** Before a screen opens (GUI scale Auto rescales here). */
    default void beforeScreen(Screen screen) {}
}
