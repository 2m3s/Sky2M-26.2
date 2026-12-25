package com.epic60869.sky2m.core.hook.commandkeys;

import com.epic60869.sky2m.core.hook.HookSlot;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.platform.InputConstants;

public interface MouseHandlerMixinHooks {
    HookSlot<MouseHandlerMixinHooks> SLOT = HookSlot.of(new MouseHandlerMixinHooks() {});

    /** Wraps {@code KeyMapping.click} for a mouse button. */
    default void wrapClick(InputConstants.Key key, Operation<Void> original) {
        original.call(key);
    }
}
