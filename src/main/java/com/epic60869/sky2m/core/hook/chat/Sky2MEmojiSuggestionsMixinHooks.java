package com.epic60869.sky2m.core.hook.chat;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.gui.components.CommandSuggestions;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Every {@code CommandSuggestions} it gets implements {@link Sky2MCommandSuggestionsAccess}. */
public interface Sky2MEmojiSuggestionsMixinHooks {
    HookSlot<Sky2MEmojiSuggestionsMixinHooks> SLOT = HookSlot.of(new Sky2MEmojiSuggestionsMixinHooks() {});

    /** Emoji (":") and Sky2M mention ("@") suggestions; cancels vanilla's when it supplies its own. */
    default void emojiSuggestions(CommandSuggestions suggestions, CallbackInfo ci) {}

    /** Width of a suggestion in the popup: room for an emoji's picture. */
    default int suggestionWidth(String text, int width) {
        return width;
    }
}
