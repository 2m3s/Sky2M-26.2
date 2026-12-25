package com.epic60869.sky2m.hooks.chat;

import com.epic60869.sky2m.core.hook.chat.Sky2MChatLineMixinHooks;
import com.epic60869.sky2m.features.misc.chat.CopyChat;
import com.epic60869.sky2m.features.misc.items.ItemEmojis;
import com.epic60869.sky2m.features.sbc.SbcChatOverlay;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Vector2f;

public final class Sky2MChatLineMixinHooksImpl implements Sky2MChatLineMixinHooks {
    @Override
    public void newFrame() {
        CopyChat.beginFrame();
        SbcChatOverlay.beginFrame();
    }

    @Override
    public void recordLine(GuiGraphicsExtractor graphics, int textTop, float opacity, FormattedCharSequence content) {
        Vector2f top = graphics.pose().transformPosition(new Vector2f(0, textTop));
        Vector2f bottom = graphics.pose().transformPosition(new Vector2f(0, textTop + 9));
        CopyChat.recordLine(content, top.y, bottom.y);
        SbcChatOverlay.recordLine(content, top.y, bottom.y);
        SbcChatOverlay.drawLineBackground(graphics, textTop, opacity, content);
    }

    @Override
    public void itemEmojis(GuiGraphicsExtractor graphics, int textTop, float opacity, FormattedCharSequence content) {
        ItemEmojis.drawChatIcons(graphics, content, textTop, opacity);
    }
}
