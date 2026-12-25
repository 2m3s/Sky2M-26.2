package com.epic60869.sky2m.hooks.chat;

import com.epic60869.sky2m.core.hook.chat.Sky2MSystemChatMixinHooks;
import com.epic60869.sky2m.features.core.Sky2MChat;
import net.minecraft.network.chat.Component;

public final class Sky2MSystemChatMixinHooksImpl implements Sky2MSystemChatMixinHooks {
    @Override
    public void onSystemChat(Component content, boolean overlay) {
        Sky2MChat.onPacket(content, overlay);
    }
}
