package com.epic60869.sky2m.core.hook.gui;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;

public interface Sky2MLeapMenuBackgroundMixinHooks {
    HookSlot<Sky2MLeapMenuBackgroundMixinHooks> SLOT = HookSlot.of(new Sky2MLeapMenuBackgroundMixinHooks() {});

    /** True: the leap menu is up, so only a dark backdrop is drawn behind it. */
    default boolean leapMenuActive(ContainerScreen screen) {
        return false;
    }
}
