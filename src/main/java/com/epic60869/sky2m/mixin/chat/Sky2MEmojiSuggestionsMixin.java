package com.epic60869.sky2m.mixin.chat;

import com.epic60869.sky2m.core.hook.chat.Sky2MEmojiSuggestionsMixinHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.CommandSuggestions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adapts NopoMod's emoji autocomplete behaviour: when the current chat token
 * starts with ':', Sky2M supplies the emoji shortcode suggestions instead of
 * vanilla command suggestions. "@na" completes the names of Sky2M players.
 */
@Mixin(CommandSuggestions.class)
public abstract class Sky2MEmojiSuggestionsMixin {
    @Inject(method = "updateCommandInfo", at = @At("TAIL"), cancellable = true)
    private void sky2m$emojiSuggestions(CallbackInfo ci) {
        Sky2MEmojiSuggestionsMixinHooks.SLOT.get().emojiSuggestions((CommandSuggestions) (Object) this, ci);
    }

    /** Room for the emoji's picture in front of its name. */
    @WrapOperation(method = "showSuggestions", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/Font;width(Ljava/lang/String;)I"))
    private int sky2m$emojiPreviewWidth(Font font, String text, Operation<Integer> original) {
        return Sky2MEmojiSuggestionsMixinHooks.SLOT.get().suggestionWidth(text, original.call(font, text));
    }
}
