package com.epic60869.sky2m.mixin.chat;

import com.epic60869.sky2m.core.hook.chat.Sky2MChatHistoryMixinHooks;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.components.ChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Chat > Chat History: the chat keeps every line (the slider at its top, the default) or that many lines instead of
 * Minecraft's 100, both the messages and the wrapped lines drawn from them.
 */
@Mixin(ChatComponent.class)
public abstract class Sky2MChatHistoryMixin {
    @ModifyExpressionValue(method = {"addMessageToDisplayQueue", "addMessageToQueue"},
        at = @At(value = "CONSTANT", args = "intValue=100"))
    private int sky2m$historyLines(int vanilla) {
        return Sky2MChatHistoryMixinHooks.SLOT.get().historyLines(vanilla);
    }
}
