package com.epic60869.sky2m.core.hook.gui;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.network.chat.TextColor;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public interface Sky2MChromaTextMixinHooks {
    HookSlot<Sky2MChromaTextMixinHooks> SLOT = HookSlot.of(new Sky2MChromaTextMixinHooks() {});

    /** A glyph's colour; {@code color}, {@code x} and {@code y} are the text builder's. */
    default void textColor(TextColor textColor, int color, float x, float y, CallbackInfoReturnable<Integer> cir) {}
}
