package com.epic60869.sky2m.mixin.chat;

import com.epic60869.sky2m.core.hook.chat.Sky2MChatHudMixinHooks;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessageSource;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatComponent.class)
public abstract class Sky2MChatHudMixin {
    /*
     * Hypixel/vanilla can reach ChatComponent through either addMessage
     * overload. The previous mixin only covered the 4-argument path, which is
     * why emojis appeared in Sky2M relay chat but not normal server chat.
     */
    @ModifyVariable(
        method = "addMessage(Lnet/minecraft/network/chat/Component;)V",
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 0
    )
    private Component sky2m$replaceSimpleChat(Component message) {
        return Sky2MChatHudMixinHooks.SLOT.get().replaceSimpleChat(message);
    }

    @ModifyVariable(
        method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/multiplayer/chat/GuiMessageSource;Lnet/minecraft/client/multiplayer/chat/GuiMessageTag;)V",
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 0
    )
    private Component sky2m$replaceFullChat(Component message) {
        return Sky2MChatHudMixinHooks.SLOT.get().replaceFullChat(message);
    }

    /** The follow-up parts of an inventory shared with [inv] are remembered, not shown (the first part is the link). */
    @Inject(
        method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/multiplayer/chat/GuiMessageSource;Lnet/minecraft/client/multiplayer/chat/GuiMessageTag;)V",
        at = @At("HEAD"), cancellable = true
    )
    private void sky2m$hideInventoryParts(Component message, MessageSignature signature,
                                             GuiMessageSource source, GuiMessageTag tag, CallbackInfo ci) {
        Sky2MChatHudMixinHooks.SLOT.get().hideInventoryParts(message, ci);
    }

    @Inject(
        method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/multiplayer/chat/GuiMessageSource;Lnet/minecraft/client/multiplayer/chat/GuiMessageTag;)V",
        at = @At("TAIL")
    )
    private void sky2m$compact(Component message, MessageSignature signature,
                                GuiMessageSource source, GuiMessageTag tag, CallbackInfo ci) {
        Sky2MChatHudMixinHooks.SLOT.get().compact((ChatComponent) (Object) this);
    }
}
