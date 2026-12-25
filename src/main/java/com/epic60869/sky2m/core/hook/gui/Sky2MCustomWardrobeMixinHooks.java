package com.epic60869.sky2m.core.hook.gui;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public interface Sky2MCustomWardrobeMixinHooks {
    HookSlot<Sky2MCustomWardrobeMixinHooks> SLOT = HookSlot.of(new Sky2MCustomWardrobeMixinHooks() {});

    default void render(AbstractContainerScreen<?> screen, GuiGraphicsExtractor graphics, int mouseX, int mouseY, CallbackInfo ci) {}

    default void mouseClicked(AbstractContainerScreen<?> screen, MouseButtonEvent event, CallbackInfoReturnable<Boolean> cir) {}

    default void mouseReleased(AbstractContainerScreen<?> screen, CallbackInfoReturnable<Boolean> cir) {}
}
