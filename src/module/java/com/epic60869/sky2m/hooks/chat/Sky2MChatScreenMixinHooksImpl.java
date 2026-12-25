package com.epic60869.sky2m.hooks.chat;

import com.epic60869.sky2m.core.hook.chat.Sky2MChatScreenAccess;
import com.epic60869.sky2m.core.hook.chat.Sky2MChatScreenMixinHooks;
import com.epic60869.sky2m.features.misc.chat.ChatCalculator;
import com.epic60869.sky2m.features.misc.chat.ChatTabs;
import com.epic60869.sky2m.features.misc.chat.SideChat;
import com.epic60869.sky2m.features.misc.chat.Sky2MCurrentChat;
import com.epic60869.sky2m.features.misc.chat.Sky2MGlobalChat;
import com.epic60869.sky2m.features.sbc.SbcChatOverlay;
import com.epic60869.sky2m.gui.Sky2MImagePreview;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Style;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public final class Sky2MChatScreenMixinHooksImpl implements Sky2MChatScreenMixinHooks {
    private static EditBox input(ChatScreen screen) {
        return ((Sky2MChatScreenAccess) screen).sky2m$input();
    }

    @Override
    public void sendChannelMessage(ChatScreen screen, KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (!Sky2MGlobalChat.isInSky2MChannel()) {
            return;
        }

        int key = event.key();
        if (key != GLFW.GLFW_KEY_ENTER && key != GLFW.GLFW_KEY_KP_ENTER) {
            return;
        }

        EditBox input = input(screen);
        String message = input.getValue().trim();
        // Let Minecraft handle slash commands normally. This is what makes
        // /s2 chat leave (and every other /command) usable while channel mode is active.
        if (message.startsWith("/")) {
            return;
        }
        if (!message.isEmpty()) {
            if (message.startsWith("!")) {
                Sky2MGlobalChat.sendBotCommand(message);
            } else {
                Sky2MGlobalChat.send(message);
            }
        }

        input.setValue("");
        screen.onClose();
        cir.setReturnValue(true);
    }

    @Override
    public void currentChatDisplay(ChatScreen screen, GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        Sky2MCurrentChat.render(graphics, screen.height);
        // Draw tabs at the same stage as Current Chat Display, before Minecraft renders command suggestions.
        ChatTabs.render(graphics, screen.height, input(screen), mouseX, mouseY);
    }

    @Override
    public void imagePreview(ChatScreen screen, GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        Minecraft mc = Minecraft.getInstance();
        var finder = new ActiveTextCollector.ClickableStyleFinder(mc.font, mouseX, mouseY);
        mc.gui.hud.getChat().captureClickableText(finder, mc.getWindow().getGuiScaledHeight(), mc.gui.hud.getGuiTicks(),
            ((Sky2MChatScreenAccess) screen).sky2m$displayMode());
        Sky2MImagePreview.render(graphics, finder.result(), mouseX, mouseY);
        SbcChatOverlay.render(graphics, screen.height, mouseX, mouseY);
    }

    @Override
    public void chatTabsClick(ChatScreen screen, MouseButtonEvent event, CallbackInfoReturnable<Boolean> cir) {
        EditBox input = input(screen);
        // The tabs sit under the command suggestions, so while a command is typed the suggestions get the click.
        if (input.getValue().startsWith("/")) return;
        if (ChatTabs.mouseClicked(event.x(), event.y(), screen.height, input)) cir.setReturnValue(true);
    }

    @Override
    public void chatTabsKey(ChatScreen screen, KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (ChatTabs.keyPressed(event.key(), event.hasControlDown(), input(screen))) cir.setReturnValue(true);
    }

    @Override
    public void chatTabsClosed() {
        ChatTabs.closed();
        SideChat.closed();
    }

    @Override
    public void sideChatScroll(double mouseX, double mouseY, double scrollY, CallbackInfoReturnable<Boolean> cir) {
        if (SideChat.mouseScrolled(mouseX, mouseY, scrollY)) cir.setReturnValue(true);
    }

    @Override
    public void sideChatClick(ChatScreen screen, MouseButtonEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return;
        Style style = SideChat.styleAt(event.x(), event.y());
        if (style == null) return;
        Sky2MChatScreenAccess access = (Sky2MChatScreenAccess) screen;
        boolean insert = access.sky2m$insertionClickMode();
        if (style.getClickEvent() == null && (!insert || style.getInsertion() == null)) return;
        if (access.sky2m$handleComponentClicked(style, insert)) cir.setReturnValue(true);
    }

    @Override
    public void sideChatHover(ChatScreen screen, GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        SideChat.renderHover(graphics, mouseX, mouseY);
        ChatCalculator.render(graphics, input(screen));
    }
}
