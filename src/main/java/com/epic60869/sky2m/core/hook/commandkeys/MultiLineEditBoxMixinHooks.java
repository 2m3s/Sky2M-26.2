package com.epic60869.sky2m.core.hook.commandkeys;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.gui.components.MultiLineEditBox;

public interface MultiLineEditBoxMixinHooks {
    HookSlot<MultiLineEditBoxMixinHooks> SLOT = HookSlot.of(new MultiLineEditBoxMixinHooks() {});

    /** The text colour a multi-line edit box draws with; vanilla uses its own {@code textColor}. */
    default int modifyColor(MultiLineEditBox box, int original) {
        return original;
    }
}
