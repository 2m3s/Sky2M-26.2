package com.epic60869.sky2m.core.hook.chat;

import com.epic60869.sky2m.core.hook.HookSlot;

public interface Sky2MCommandCaseMixinHooks {
    HookSlot<Sky2MCommandCaseMixinHooks> SLOT = HookSlot.of(new Sky2MCommandCaseMixinHooks() {});

    /** Misc > Warp Shortcuts: a typed command (case already normalised) rewritten, e.g. /dhub to /warp dhub. */
    default String rewrite(String command) {
        return command;
    }
}
