package com.epic60869.sky2m.core.hook.chat;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Every {@code AbstractSignEditScreen} it gets implements {@link Sky2MSignEditAccess}. */
public interface Sky2MSignEditMixinHooks {
    HookSlot<Sky2MSignEditMixinHooks> SLOT = HookSlot.of(new Sky2MSignEditMixinHooks() {});

    /** Sign Calculator: the value above a number sign. */
    default void showValue(AbstractSignEditScreen screen, GuiGraphicsExtractor graphics) {}

    /** Sign Calculator: the worked-out value goes on the sign when it is sent. */
    default void sendValue(AbstractSignEditScreen screen) {}

    /** Sign Autofill: the sign screen was built (the menu that opened it is still the current screen). */
    default void prepareAutofill(AbstractSignEditScreen screen) {}

    /** Sign Autofill: the suggestion filled in and selected. */
    default void autofill(AbstractSignEditScreen screen) {}

    /** Enter Confirms Signs. */
    default void enterConfirms(AbstractSignEditScreen screen, KeyEvent event, CallbackInfoReturnable<Boolean> cir) {}

    /** Sign Autofill: remembers the amount sent. */
    default void rememberAmount(AbstractSignEditScreen screen) {}
}
