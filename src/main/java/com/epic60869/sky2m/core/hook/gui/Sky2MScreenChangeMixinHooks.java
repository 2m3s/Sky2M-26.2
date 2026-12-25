package com.epic60869.sky2m.core.hook.gui;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.gui.screens.Screen;

public interface Sky2MScreenChangeMixinHooks {
    HookSlot<Sky2MScreenChangeMixinHooks> SLOT = HookSlot.of(new Sky2MScreenChangeMixinHooks() {});

    /** The screen to open instead of {@code newScreen}, or null to open it. */
    default Screen onScreenChange(Screen oldScreen, Screen newScreen) {
        return null;
    }
}
