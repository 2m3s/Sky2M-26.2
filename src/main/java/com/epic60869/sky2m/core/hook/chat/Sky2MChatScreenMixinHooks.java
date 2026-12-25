package com.epic60869.sky2m.core.hook.chat;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Every {@code ChatScreen} it gets implements {@link Sky2MChatScreenAccess}. */
public interface Sky2MChatScreenMixinHooks {
    HookSlot<Sky2MChatScreenMixinHooks> SLOT = HookSlot.of(new Sky2MChatScreenMixinHooks() {});

    /** Sky2M chat channel: Enter sends the message there. */
    default void sendChannelMessage(ChatScreen screen, KeyEvent event, CallbackInfoReturnable<Boolean> cir) {}

    /** Current Chat Display and Chat Tabs, before the screen draws. */
    default void currentChatDisplay(ChatScreen screen, GuiGraphicsExtractor graphics, int mouseX, int mouseY) {}

    /** Image preview and the SBC overlay, after the screen draws. */
    default void imagePreview(ChatScreen screen, GuiGraphicsExtractor graphics, int mouseX, int mouseY) {}

    default void chatTabsClick(ChatScreen screen, MouseButtonEvent event, CallbackInfoReturnable<Boolean> cir) {}

    default void chatTabsKey(ChatScreen screen, KeyEvent event, CallbackInfoReturnable<Boolean> cir) {}

    default void chatTabsClosed() {}

    default void sideChatScroll(double mouseX, double mouseY, double scrollY, CallbackInfoReturnable<Boolean> cir) {}

    default void sideChatClick(ChatScreen screen, MouseButtonEvent event, CallbackInfoReturnable<Boolean> cir) {}

    default void sideChatHover(ChatScreen screen, GuiGraphicsExtractor graphics, int mouseX, int mouseY) {}
}
