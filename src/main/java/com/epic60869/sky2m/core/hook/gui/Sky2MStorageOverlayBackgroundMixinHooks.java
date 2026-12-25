package com.epic60869.sky2m.core.hook.gui;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;

public interface Sky2MStorageOverlayBackgroundMixinHooks {
    HookSlot<Sky2MStorageOverlayBackgroundMixinHooks> SLOT = HookSlot.of(new Sky2MStorageOverlayBackgroundMixinHooks() {});

    /** True: the chest's background texture isn't drawn. */
    default boolean hideBackground(ContainerScreen screen) {
        return false;
    }
}
