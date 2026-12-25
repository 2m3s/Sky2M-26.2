package com.epic60869.sky2m.hooks.chat;

import com.epic60869.sky2m.core.hook.chat.Sky2MChatPeekMixinHooks;
import com.epic60869.sky2m.features.qol.ChatPeek;
import net.minecraft.client.gui.components.ChatComponent;

public final class Sky2MChatPeekMixinHooksImpl implements Sky2MChatPeekMixinHooks {
    @Override
    public ChatComponent.DisplayMode displayMode(ChatComponent.DisplayMode mode) {
        return ChatPeek.peeking() ? ChatComponent.DisplayMode.FOREGROUND : mode;
    }
}
