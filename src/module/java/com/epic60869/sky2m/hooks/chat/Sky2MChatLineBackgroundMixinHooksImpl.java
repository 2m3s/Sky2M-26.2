package com.epic60869.sky2m.hooks.chat;

import com.epic60869.sky2m.core.hook.chat.Sky2MChatLineBackgroundMixinHooks;
import com.epic60869.sky2m.features.misc.items.ItemEmojis;
import com.epic60869.sky2m.features.sbc.SbcChatOverlay;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.FormattedCharSequence;

public final class Sky2MChatLineBackgroundMixinHooksImpl implements Sky2MChatLineBackgroundMixinHooks {
    @Override
    public void mentionHighlight(GuiGraphicsExtractor graphics, int textTop, float opacity, FormattedCharSequence content) {
        SbcChatOverlay.drawLineBackground(graphics, textTop, opacity, content);
    }

    @Override
    public void itemEmojis(GuiGraphicsExtractor graphics, int textTop, float opacity, FormattedCharSequence content) {
        ItemEmojis.drawChatIcons(graphics, content, textTop, opacity);
    }
}
