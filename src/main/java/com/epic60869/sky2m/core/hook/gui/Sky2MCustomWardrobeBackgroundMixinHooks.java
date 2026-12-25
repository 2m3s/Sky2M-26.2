package com.epic60869.sky2m.core.hook.gui;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;

public interface Sky2MCustomWardrobeBackgroundMixinHooks {
    HookSlot<Sky2MCustomWardrobeBackgroundMixinHooks> SLOT = HookSlot.of(new Sky2MCustomWardrobeBackgroundMixinHooks() {});

    /** True: the chest's background texture isn't drawn. */
    default boolean hideBackground(ContainerScreen screen) {
        return false;
    }
}
