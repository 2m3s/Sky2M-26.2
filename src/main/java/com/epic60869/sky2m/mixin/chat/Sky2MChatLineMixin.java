package com.epic60869.sky2m.mixin.chat;

import com.epic60869.sky2m.core.hook.chat.Sky2MChatLineMixinHooks;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Copy Chat: records where each chat line is really drawn while chat is open (vanilla's own layout, including any
 * chat scale, spacing or position another mod applies), so copying picks the line that's under the mouse.
 */
@Mixin(targets = "net.minecraft.client.gui.components.ChatComponent$DrawingFocusedGraphicsAccess")
public abstract class Sky2MChatLineMixin {
    @Shadow @Final private GuiGraphicsExtractor graphics;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void sky2m$newFrame(CallbackInfo ci) {
        Sky2MChatLineMixinHooks.SLOT.get().newFrame();
    }

    @Inject(method = "handleMessage", at = @At("HEAD"))
    private void sky2m$recordLine(int textTop, float opacity, FormattedCharSequence content, CallbackInfoReturnable<Boolean> cir) {
        Sky2MChatLineMixinHooks.SLOT.get().recordLine(graphics, textTop, opacity, content);
    }

    /** Item emojis: their icons go into the gaps left for them in the line. */
    @Inject(method = "handleMessage", at = @At("TAIL"))
    private void sky2m$itemEmojis(int textTop, float opacity, FormattedCharSequence content, CallbackInfoReturnable<Boolean> cir) {
        Sky2MChatLineMixinHooks.SLOT.get().itemEmojis(graphics, textTop, opacity, content);
    }
}
