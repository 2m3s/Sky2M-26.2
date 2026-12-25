package com.epic60869.sky2m.core.hook.chat;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.gui.components.ChatComponent;

public interface Sky2MChatPeekMixinHooks {
    HookSlot<Sky2MChatPeekMixinHooks> SLOT = HookSlot.of(new Sky2MChatPeekMixinHooks() {});

    /** Chat Peeking: the mode the HUD chat is drawn in. */
    default ChatComponent.DisplayMode displayMode(ChatComponent.DisplayMode mode) {
        return mode;
    }
}
