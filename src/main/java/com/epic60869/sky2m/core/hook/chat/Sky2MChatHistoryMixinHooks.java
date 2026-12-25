package com.epic60869.sky2m.core.hook.chat;

import com.epic60869.sky2m.core.hook.HookSlot;

public interface Sky2MChatHistoryMixinHooks {
    HookSlot<Sky2MChatHistoryMixinHooks> SLOT = HookSlot.of(new Sky2MChatHistoryMixinHooks() {});

    /** Chat > Chat History: how many lines the chat keeps in place of Minecraft's 100. */
    default int historyLines(int vanilla) {
        return vanilla;
    }
}
