package com.epic60869.sky2m.core.hook.chat;

import com.epic60869.sky2m.core.hook.HookSlot;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public interface Sky2MEmojiPreviewMixinHooks {
    HookSlot<Sky2MEmojiPreviewMixinHooks> SLOT = HookSlot.of(new Sky2MEmojiPreviewMixinHooks() {});

    /** Emoji autocomplete: a suggestion's text, with the emoji's picture in front of it. */
    default void drawSuggestion(GuiGraphicsExtractor graphics, Font font, String text, int x, int y, int color, Operation<Void> original) {
        original.call(graphics, font, text, x, y, color);
    }
}
