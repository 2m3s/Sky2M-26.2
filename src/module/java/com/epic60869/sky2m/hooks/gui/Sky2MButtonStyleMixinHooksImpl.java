package com.epic60869.sky2m.hooks.gui;

import com.epic60869.sky2m.core.hook.gui.Sky2MButtonStyleMixinHooks;
import com.epic60869.sky2m.gui.Sky2MGuiStyle;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public final class Sky2MButtonStyleMixinHooksImpl implements Sky2MButtonStyleMixinHooks {
    @Override
    public void settingsStyle(AbstractButton button, GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (button.getClass() != Button.Plain.class) return;
        Screen screen = Minecraft.getInstance().gui.screen();
        if (screen == null || !screen.getClass().getName().startsWith("com.epic60869.sky2m.")) return;
        Sky2MGuiStyle.button(graphics, Minecraft.getInstance().font, label(button.getMessage()), button.getX(), button.getY(),
            button.getWidth(), button.getHeight(), button.isHoveredOrFocused(), false, button.active);
        ci.cancel();
    }

    /** The label's text, keeping a whole-label colour (Smart Disconnect's red "Disconnect") as a colour code. */
    private static String label(Component message) {
        String text = message.getString();
        TextColor colour = message.getStyle().getColor();
        if (colour == null) return text;
        for (ChatFormatting code : ChatFormatting.values()) {
            // ChatFormatting's toString() is its "§c"-style code.
            if (colour.equals(TextColor.fromLegacyFormat(code))) return code + text;
        }
        return text;
    }
}
