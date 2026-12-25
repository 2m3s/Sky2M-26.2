package com.epic60869.sky2m.hooks.chat;

import com.epic60869.sky2m.core.hook.chat.Sky2MCommandCaseMixinHooks;
import com.epic60869.sky2m.features.misc.system.WarpShortcuts;

public final class Sky2MCommandCaseMixinHooksImpl implements Sky2MCommandCaseMixinHooks {
    @Override
    public String rewrite(String command) {
        return WarpShortcuts.rewrite(command);
    }
}
