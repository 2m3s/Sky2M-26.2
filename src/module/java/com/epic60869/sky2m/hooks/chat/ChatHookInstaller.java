package com.epic60869.sky2m.hooks.chat;

import com.epic60869.sky2m.core.hook.chat.*;

/** Puts the chat mixins' feature code ({@code mixin/chat}) into their hook slots. */
public final class ChatHookInstaller {
    private ChatHookInstaller() {}

    public static void install() {
        Sky2MChatHistoryMixinHooks.SLOT.set(new Sky2MChatHistoryMixinHooksImpl());
        Sky2MChatHudMixinHooks.SLOT.set(new Sky2MChatHudMixinHooksImpl());
        Sky2MChatLineBackgroundMixinHooks.SLOT.set(new Sky2MChatLineBackgroundMixinHooksImpl());
        Sky2MChatLineMixinHooks.SLOT.set(new Sky2MChatLineMixinHooksImpl());
        Sky2MChatPeekMixinHooks.SLOT.set(new Sky2MChatPeekMixinHooksImpl());
        Sky2MChatScreenMixinHooks.SLOT.set(new Sky2MChatScreenMixinHooksImpl());
        Sky2MChatScrollMixinHooks.SLOT.set(new Sky2MChatScrollMixinHooksImpl());
        Sky2MCommandAutofillMixinHooks.SLOT.set(new Sky2MCommandAutofillMixinHooksImpl());
        Sky2MCommandCaseMixinHooks.SLOT.set(new Sky2MCommandCaseMixinHooksImpl());
        Sky2MEmojiPreviewMixinHooks.SLOT.set(new Sky2MEmojiPreviewMixinHooksImpl());
        Sky2MEmojiSuggestionsMixinHooks.SLOT.set(new Sky2MEmojiSuggestionsMixinHooksImpl());
        Sky2MSearchSignMixinHooks.SLOT.set(new Sky2MSearchSignMixinHooksImpl());
        Sky2MSignEditMixinHooks.SLOT.set(new Sky2MSignEditMixinHooksImpl());
        Sky2MSystemChatMixinHooks.SLOT.set(new Sky2MSystemChatMixinHooksImpl());
    }
}
