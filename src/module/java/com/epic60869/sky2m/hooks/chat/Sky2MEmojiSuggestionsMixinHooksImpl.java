package com.epic60869.sky2m.hooks.chat;

import com.epic60869.sky2m.core.hook.chat.Sky2MCommandSuggestionsAccess;
import com.epic60869.sky2m.core.hook.chat.Sky2MEmojiSuggestionsMixinHooks;
import com.epic60869.sky2m.features.misc.chat.Sky2MGlobalChat;
import com.epic60869.sky2m.features.misc.items.ItemEmojis;
import com.epic60869.sky2m.features.sbc.Sbc;
import com.epic60869.sky2m.features.sbc.SbcChat;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Locale;
import java.util.regex.Pattern;

public final class Sky2MEmojiSuggestionsMixinHooksImpl implements Sky2MEmojiSuggestionsMixinHooks {
    private static final Pattern WHITESPACE = Pattern.compile("\\s+");

    @Override
    public void emojiSuggestions(CommandSuggestions suggestions, CallbackInfo ci) {
        if (mentionSuggestions(suggestions)) {
            ci.cancel();
            return;
        }
        if (!ItemEmojis.autocompleteEnabled()) return;

        EditBox input = ((Sky2MCommandSuggestionsAccess) suggestions).sky2m$input();
        String text = input.getValue();
        int cursor = input.getCursorPosition();
        if (cursor <= 0 || cursor > text.length()) return;

        String uptoCursor = text.substring(0, cursor);
        int whitespace = lastWhitespaceEnd(uptoCursor);
        String token = uptoCursor.substring(whitespace);

        if (!token.startsWith(":")) return;
        if (token.indexOf(':', 1) >= 0) return;

        // A short list (up to 50), not every emoji: typing ':' listed thousands and lagged.
        SuggestionsBuilder builder = new SuggestionsBuilder(uptoCursor, whitespace);
        for (String emoji : ItemEmojis.suggestions(token)) builder.suggest(emoji);
        show(suggestions, builder);
        ci.cancel();
    }

    @Override
    public int suggestionWidth(String text, int width) {
        return ItemEmojis.isEmojiSuggestion(text) ? width + ItemEmojis.PREVIEW_WIDTH : width;
    }

    /** "@na" completes the names of Sky2M players (in /s2c, or anywhere while in the Sky2M channel). */
    private static boolean mentionSuggestions(CommandSuggestions suggestions) {
        if (!Sbc.config().chat.mentionCompletion) return false;
        EditBox input = ((Sky2MCommandSuggestionsAccess) suggestions).sky2m$input();
        String text = input.getValue();
        boolean sbc = text.startsWith("/s2c ") || text.startsWith("/s2 chat ") || text.startsWith("/sky2m chat ")
            || (Sky2MGlobalChat.isInSky2MChannel() && !text.startsWith("/"));
        if (!sbc) return false;
        int cursor = input.getCursorPosition();
        if (cursor <= 0 || cursor > text.length()) return false;
        String uptoCursor = text.substring(0, cursor);
        int whitespace = lastWhitespaceEnd(uptoCursor);
        String token = uptoCursor.substring(whitespace);
        if (!token.startsWith("@")) return false;
        String typed = token.substring(1).toLowerCase(Locale.ROOT);
        SuggestionsBuilder builder = new SuggestionsBuilder(uptoCursor, whitespace);
        for (String name : SbcChat.mentionNames()) {
            if (name.toLowerCase(Locale.ROOT).startsWith(typed)) builder.suggest("@" + name);
        }
        show(suggestions, builder);
        return true;
    }

    /** The built list becomes the pending suggestions, shown once it is done (if it is still the pending one). */
    private static void show(CommandSuggestions suggestions, SuggestionsBuilder builder) {
        Sky2MCommandSuggestionsAccess access = (Sky2MCommandSuggestionsAccess) suggestions;
        access.sky2m$setPendingSuggestions(builder.buildFuture());
        access.sky2m$pendingSuggestions().thenRun(() -> {
            var pending = access.sky2m$pendingSuggestions();
            if (pending != null && pending.isDone()) suggestions.showSuggestions(false);
        });
    }

    private static int lastWhitespaceEnd(String text) {
        int end = 0;
        var matcher = WHITESPACE.matcher(text);
        while (matcher.find()) end = matcher.end();
        return end;
    }
}
