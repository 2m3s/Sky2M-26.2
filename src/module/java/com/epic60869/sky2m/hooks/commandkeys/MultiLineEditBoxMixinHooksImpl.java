// Moved out of the CommandKeys mixins (Copyright 2026 TerminalMC, Apache-2.0; modified for Sky2M).
package com.epic60869.sky2m.hooks.commandkeys;

import com.epic60869.sky2m.commandkeys.gui.widget.field.MultiLineTextField;
import com.epic60869.sky2m.core.hook.commandkeys.MultiLineEditBoxMixinHooks;
import net.minecraft.client.gui.components.MultiLineEditBox;

public class MultiLineEditBoxMixinHooksImpl implements MultiLineEditBoxMixinHooks {
    @Override
    public int modifyColor(MultiLineEditBox box, int original) {
        if (box instanceof MultiLineTextField multiLineTextField) {
            return multiLineTextField.getTextColor();
        }
        return original;
    }
}
