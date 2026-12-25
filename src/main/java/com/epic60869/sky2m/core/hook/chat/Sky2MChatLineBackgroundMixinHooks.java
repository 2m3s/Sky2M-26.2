package com.epic60869.sky2m.core.hook.chat;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.FormattedCharSequence;

public interface Sky2MChatLineBackgroundMixinHooks {
    HookSlot<Sky2MChatLineBackgroundMixinHooks> SLOT = HookSlot.of(new Sky2MChatLineBackgroundMixinHooks() {});

    /** SBC mentions: the highlight behind a HUD chat line. */
    default void mentionHighlight(GuiGraphicsExtractor graphics, int textTop, float opacity, FormattedCharSequence content) {}

    /** Item emojis: their icons in a HUD chat line. */
    default void itemEmojis(GuiGraphicsExtractor graphics, int textTop, float opacity, FormattedCharSequence content) {}
}
