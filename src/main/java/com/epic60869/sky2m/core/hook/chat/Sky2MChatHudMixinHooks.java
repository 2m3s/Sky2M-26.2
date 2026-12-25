package com.epic60869.sky2m.core.hook.chat;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public interface Sky2MChatHudMixinHooks {
    HookSlot<Sky2MChatHudMixinHooks> SLOT = HookSlot.of(new Sky2MChatHudMixinHooks() {});

    /** {@code addMessage(Component)}: emojis, nicks, screenshot links, shared items. */
    default Component replaceSimpleChat(Component message) {
        return message;
    }

    /** The 4-argument {@code addMessage}: the same plus Chat Tabs' timestamp. */
    default Component replaceFullChat(Component message) {
        return message;
    }

    /** The follow-up parts of an inventory shared with [inv] are remembered, not shown. */
    default void hideInventoryParts(Component message, CallbackInfo ci) {}

    /** Chat compactor, after a message was added (the chat implements {@code Sky2MChatComponentAccessor}). */
    default void compact(ChatComponent chat) {}
}
