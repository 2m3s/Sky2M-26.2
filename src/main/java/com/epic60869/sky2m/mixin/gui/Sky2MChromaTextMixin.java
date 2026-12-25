package com.epic60869.sky2m.mixin.gui;

import com.epic60869.sky2m.core.hook.gui.Sky2MChromaTextMixinHooks;
import net.minecraft.network.chat.TextColor;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Chroma nicknames: letters coloured Sky2MNick#CHROMA_MARK + their place in the name get the moving
 * rainbow colour when they're drawn, so the name animates everywhere text is drawn (chat, tab, nametags, screens).
 */
@Mixin(targets = "net.minecraft.client.gui.Font$PreparedTextBuilder")
public abstract class Sky2MChromaTextMixin {
    @Shadow @Final private int color;
    @Shadow private float x;
    @Shadow private float y;

    @Inject(method = "getTextColor", at = @At("HEAD"), cancellable = true)
    private void sky2m$chroma(TextColor textColor, CallbackInfoReturnable<Integer> cir) {
        Sky2MChromaTextMixinHooks.SLOT.get().textColor(textColor, color, x, y, cir);
    }
}
