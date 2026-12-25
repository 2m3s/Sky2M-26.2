package com.epic60869.sky2m.hooks.chat;

import com.epic60869.sky2m.config.Sky2MConfig;
import com.epic60869.sky2m.core.hook.chat.Sky2MSignEditAccess;
import com.epic60869.sky2m.core.hook.chat.Sky2MSignEditMixinHooks;
import com.epic60869.sky2m.custom.util.Compat;
import com.epic60869.sky2m.features.misc.chat.SignAutofill;
import com.epic60869.sky2m.features.misc.chat.SignCalculator;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.font.TextFieldHelper;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public final class Sky2MSignEditMixinHooksImpl implements Sky2MSignEditMixinHooks {
    private static Sky2MSignEditAccess access(AbstractSignEditScreen screen) {
        return (Sky2MSignEditAccess) screen;
    }

    @Override
    public void showValue(AbstractSignEditScreen screen, GuiGraphicsExtractor graphics) {
        String[] messages = access(screen).sky2m$messages();
        if (!SignCalculator.enabled() || !SignCalculator.isInputSign(messages)) return;
        Component preview = SignCalculator.preview(messages[0]);
        if (preview != null) graphics.centeredText(access(screen).sky2m$font(), preview, screen.width / 2, 55, 0xFFFFFFFF);
    }

    @Override
    public void sendValue(AbstractSignEditScreen screen) {
        String[] messages = access(screen).sky2m$messages();
        if (!SignCalculator.enabled() || !SignCalculator.isInputSign(messages) || messages[0].isBlank()) return;
        messages[0] = SignCalculator.result(messages[0], messages[2].contains("price"));
    }

    @Override
    public void prepareAutofill(AbstractSignEditScreen screen) {
        SignAutofill.onSignCreated(access(screen).sky2m$messages());
    }

    @Override
    public void autofill(AbstractSignEditScreen screen) {
        Sky2MSignEditAccess access = access(screen);
        String suggestion = SignAutofill.takeSuggestion();
        TextFieldHelper signField = access.sky2m$signField();
        if (suggestion == null || !access.sky2m$messages()[0].isBlank() || signField == null) return;
        access.sky2m$setMessage(suggestion);
        signField.selectAll();
    }

    @Override
    public void enterConfirms(AbstractSignEditScreen screen, KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        Sky2MConfig c = Sky2MConfig.current();
        if (c == null || !c.inventory.signEnterConfirms || !event.isConfirmation() || !Compat.isOnSkyblock()) return;
        access(screen).sky2m$onDone();
        cir.setReturnValue(true);
    }

    @Override
    public void rememberAmount(AbstractSignEditScreen screen) {
        SignAutofill.onSignDone(access(screen).sky2m$messages());
    }
}
