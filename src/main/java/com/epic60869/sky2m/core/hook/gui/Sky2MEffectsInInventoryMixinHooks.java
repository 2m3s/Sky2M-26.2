package com.epic60869.sky2m.core.hook.gui;

import com.epic60869.sky2m.core.hook.HookSlot;

public interface Sky2MEffectsInInventoryMixinHooks {
    HookSlot<Sky2MEffectsInInventoryMixinHooks> SLOT = HookSlot.of(new Sky2MEffectsInInventoryMixinHooks() {});

    /** True: the potion effect list beside inventories isn't drawn. */
    default boolean hideStatusEffects() {
        return false;
    }
}
