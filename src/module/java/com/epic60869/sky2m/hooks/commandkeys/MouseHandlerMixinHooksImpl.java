// Moved out of the CommandKeys mixins (Copyright 2026 TerminalMC, Apache-2.0; modified for Sky2M).
package com.epic60869.sky2m.hooks.commandkeys;

import com.epic60869.sky2m.commandkeys.util.KeybindUtil;
import com.epic60869.sky2m.core.hook.commandkeys.MouseHandlerMixinHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;

public class MouseHandlerMixinHooksImpl implements MouseHandlerMixinHooks {
    @Override
    public void wrapClick(InputConstants.Key key, Operation<Void> original) {
        int cancel = KeybindUtil.handleKey(key);
        if (cancel == 2) {
            KeyMapping.set(key, false);
        } else {
            original.call(key);
        }
    }
}
