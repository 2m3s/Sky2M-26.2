package com.epic60869.sky2m.hooks.chat;

import com.epic60869.sky2m.config.Sky2MConfig;
import com.epic60869.sky2m.core.hook.chat.Sky2MChatHistoryMixinHooks;

public final class Sky2MChatHistoryMixinHooksImpl implements Sky2MChatHistoryMixinHooks {
    @Override
    public int historyLines(int vanilla) {
        Sky2MConfig config = Sky2MConfig.current();
        if (config == null) return vanilla;
        int lines = config.chat.chatHistoryLines;
        if (lines >= Sky2MConfig.Chat.UNLIMITED_CHAT_HISTORY) return Integer.MAX_VALUE;
        return Math.max(vanilla, lines);
    }
}
