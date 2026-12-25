package com.epic60869.sky2m.mixin.chat;

import com.epic60869.sky2m.core.hook.chat.Sky2MCommandAutofillMixinHooks;
import com.epic60869.sky2m.core.hook.chat.Sky2MCommandSuggestionsAccess;
import com.mojang.brigadier.suggestion.Suggestions;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.concurrent.CompletableFuture;

/**
 * Command Autofill: after vanilla works out the suggestions for the chat input, swaps in Sky2M's own for
 * {@code /bz}, {@code /ahs}, {@code /viewrecipe}... (see {@code CommandAutofill}) as the pending suggestions, so the
 * popup, Tab, arrow keys and clicking work exactly as for server suggestions.
 * Also gives the suggestion hooks (here and in {@link Sky2MEmojiSuggestionsMixin}) the private fields they need.
 */
@Mixin(CommandSuggestions.class)
public abstract class Sky2MCommandAutofillMixin implements Sky2MCommandSuggestionsAccess {
    @Shadow
    @Final
    EditBox input;

    @Shadow
    @Final
    private Screen screen;

    @Shadow
    @Nullable
    private CompletableFuture<Suggestions> pendingSuggestions;

    @Shadow
    @Nullable
    private CommandSuggestions.SuggestionsList suggestions;

    @Shadow
    private boolean keepSuggestions;

    @Shadow
    private boolean allowSuggestions;

    @Override
    public EditBox sky2m$input() {
        return input;
    }

    @Override
    public Screen sky2m$screen() {
        return screen;
    }

    @Override
    public CompletableFuture<Suggestions> sky2m$pendingSuggestions() {
        return pendingSuggestions;
    }

    @Override
    public void sky2m$setPendingSuggestions(CompletableFuture<Suggestions> pending) {
        pendingSuggestions = pending;
    }

    @Override
    public boolean sky2m$keepingSuggestions() {
        return suggestions != null && keepSuggestions;
    }

    @Override
    public boolean sky2m$allowSuggestions() {
        return allowSuggestions;
    }

    @Inject(method = "updateCommandInfo", at = @At("TAIL"))
    private void sky2m$commandAutofill(CallbackInfo ci) {
        Sky2MCommandAutofillMixinHooks.SLOT.get().commandAutofill((CommandSuggestions) (Object) this);
    }
}
