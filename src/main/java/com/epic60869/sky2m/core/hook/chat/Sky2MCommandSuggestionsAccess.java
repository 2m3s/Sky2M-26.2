package com.epic60869.sky2m.core.hook.chat;

import com.mojang.brigadier.suggestion.Suggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;

import java.util.concurrent.CompletableFuture;

/** What the suggestion hooks need from {@code CommandSuggestions}' private members; {@code Sky2MCommandAutofillMixin} implements it. */
public interface Sky2MCommandSuggestionsAccess {
    EditBox sky2m$input();

    Screen sky2m$screen();

    CompletableFuture<Suggestions> sky2m$pendingSuggestions();

    void sky2m$setPendingSuggestions(CompletableFuture<Suggestions> pending);

    /** True while vanilla keeps the current list (Tab cycling through it). */
    boolean sky2m$keepingSuggestions();

    boolean sky2m$allowSuggestions();
}
