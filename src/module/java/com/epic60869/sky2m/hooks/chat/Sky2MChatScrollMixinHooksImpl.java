package com.epic60869.sky2m.hooks.chat;

import com.epic60869.sky2m.config.Sky2MConfig;
import com.epic60869.sky2m.core.hook.chat.Sky2MChatScrollMixinHooks;

public final class Sky2MChatScrollMixinHooksImpl implements Sky2MChatScrollMixinHooks {
    @Override
    public boolean enabled() {
        Sky2MConfig c = Sky2MConfig.current();
        return c != null && c.chat != null && c.chat.keepScrollPosition;
    }
}
