package com.epic60869.sky2m.core.hook.chat;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.FormattedCharSequence;

public interface Sky2MChatLineMixinHooks {
    HookSlot<Sky2MChatLineMixinHooks> SLOT = HookSlot.of(new Sky2MChatLineMixinHooks() {});

    /** A new frame of the open chat. */
    default void newFrame() {}

    /** Copy Chat / SBC: where an open-chat line is really drawn, and the mention highlight behind it. */
    default void recordLine(GuiGraphicsExtractor graphics, int textTop, float opacity, FormattedCharSequence content) {}

    /** Item emojis: their icons in an open-chat line. */
    default void itemEmojis(GuiGraphicsExtractor graphics, int textTop, float opacity, FormattedCharSequence content) {}
}
