package com.epic60869.sky2m.hooks.chat;

import com.epic60869.sky2m.core.hook.chat.Sky2MCommandAutofillMixinHooks;
import com.epic60869.sky2m.core.hook.chat.Sky2MCommandSuggestionsAccess;
import com.epic60869.sky2m.features.misc.chat.CommandAutofill;
import com.mojang.brigadier.suggestion.Suggestions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;

import java.util.concurrent.CompletableFuture;

public final class Sky2MCommandAutofillMixinHooksImpl implements Sky2MCommandAutofillMixinHooks {
    @Override
    public void commandAutofill(CommandSuggestions suggestions) {
        Sky2MCommandSuggestionsAccess access = (Sky2MCommandSuggestionsAccess) suggestions;
        if (!(access.sky2m$screen() instanceof ChatScreen)) return;
        // Vanilla keeps the current list while Tab cycles through it.
        if (access.sky2m$keepingSuggestions()) return;
        EditBox input = access.sky2m$input();
        String text = input.getValue();
        int cursor = input.getCursorPosition();
        if (cursor <= 0 || cursor > text.length()) return;
        String uptoCursor = text.substring(0, cursor);
        Suggestions ours = CommandAutofill.suggest(uptoCursor);
        if (ours == null) return;

        // Replace server suggestions instead of merging them. Hypixel's own AH/Bazaar
        // search suggestions can otherwise take over the popup and show its search menu.
        CompletableFuture<Suggestions> mine = CompletableFuture.completedFuture(ours);
        access.sky2m$setPendingSuggestions(mine);
        if (access.sky2m$allowSuggestions() && Minecraft.getInstance().options.autoSuggestions().get()) suggestions.showSuggestions(false);
    }
}
