package com.epic60869.sky2m.core.hook.commandkeys;

import com.epic60869.sky2m.core.hook.HookSlot;
import com.mojang.blaze3d.platform.InputConstants;

public interface KeyboardHandlerMixinHooks {
    HookSlot<KeyboardHandlerMixinHooks> SLOT = HookSlot.of(new KeyboardHandlerMixinHooks() {});

    /** A key was pressed: 0 = let it through, 1 = cancel the typed character, 2 = cancel the key and the character. */
    default int handleKey(InputConstants.Key key) {
        return 0;
    }
}
