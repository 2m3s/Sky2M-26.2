package com.epic60869.sky2m.core.hook.chat;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.gui.components.CommandSuggestions;

/** Every {@code CommandSuggestions} it gets implements {@link Sky2MCommandSuggestionsAccess}. */
public interface Sky2MCommandAutofillMixinHooks {
    HookSlot<Sky2MCommandAutofillMixinHooks> SLOT = HookSlot.of(new Sky2MCommandAutofillMixinHooks() {});

    /** Command Autofill, after vanilla worked out the suggestions. */
    default void commandAutofill(CommandSuggestions suggestions) {}
}
