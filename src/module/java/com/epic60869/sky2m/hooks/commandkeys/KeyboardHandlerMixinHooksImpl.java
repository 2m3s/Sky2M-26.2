// Moved out of the CommandKeys mixins (Copyright 2026 TerminalMC, Apache-2.0; modified for Sky2M).
package com.epic60869.sky2m.hooks.commandkeys;

import com.epic60869.sky2m.commandkeys.util.KeybindUtil;
import com.epic60869.sky2m.core.hook.commandkeys.KeyboardHandlerMixinHooks;
import com.mojang.blaze3d.platform.InputConstants;

public class KeyboardHandlerMixinHooksImpl implements KeyboardHandlerMixinHooks {
    @Override
    public int handleKey(InputConstants.Key key) {
        return KeybindUtil.handleKey(key);
    }
}
