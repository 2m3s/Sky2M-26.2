package com.epic60869.sky2m.hooks.chat;

import com.epic60869.sky2m.core.hook.chat.Sky2MEmojiPreviewMixinHooks;
import com.epic60869.sky2m.features.misc.items.ItemEmojis;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class Sky2MEmojiPreviewMixinHooksImpl implements Sky2MEmojiPreviewMixinHooks {
    @Override
    public void drawSuggestion(GuiGraphicsExtractor graphics, Font font, String text, int x, int y, int color, Operation<Void> original) {
        if (!ItemEmojis.isEmojiSuggestion(text)) {
            original.call(graphics, font, text, x, y, color);
            return;
        }
        ItemEmojis.drawPreview(graphics, text, x, y - 1);
        original.call(graphics, font, text, x + ItemEmojis.PREVIEW_WIDTH, y, color);
    }
}
