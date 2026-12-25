package com.epic60869.sky2m.core.hook.chat;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.network.chat.Component;

public interface Sky2MSystemChatMixinHooks {
    HookSlot<Sky2MSystemChatMixinHooks> SLOT = HookSlot.of(new Sky2MSystemChatMixinHooks() {});

    /** Every system chat packet, before any mod can hide the message. */
    default void onSystemChat(Component content, boolean overlay) {}
}
