package com.epic60869.sky2m.hooks.gui;

import com.epic60869.sky2m.core.hook.gui.Sky2MChromaTextMixinHooks;
import com.epic60869.sky2m.features.misc.nick.Sky2MNick;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public final class Sky2MChromaTextMixinHooksImpl implements Sky2MChromaTextMixinHooks {
    @Override
    public void textColor(TextColor textColor, int color, float x, float y, CallbackInfoReturnable<Integer> cir) {
        if (textColor == null) return;
        int value = textColor.getValue();
        int mark = value & 0xFFFF00;
        if (mark == Sky2MNick.CHROMA_MARK) {
            cir.setReturnValue(ARGB.color(ARGB.alpha(color), Sky2MNick.chroma((value & 0xFF) / 256f)));
        } else if (mark == Sky2MNick.CHROMA_SCREEN_MARK) {
            // x is where this glyph starts, so the hue moves smoothly letter by letter and line by line.
            cir.setReturnValue(ARGB.color(ARGB.alpha(color), Sky2MNick.screenChroma(x, y)));
        }
    }
}
