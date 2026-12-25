package com.epic60869.sky2m.core.hook.gui;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public interface Sky2MButtonStyleMixinHooks {
    HookSlot<Sky2MButtonStyleMixinHooks> SLOT = HookSlot.of(new Sky2MButtonStyleMixinHooks() {});

    /** Before a button draws itself; cancel to draw it another way. */
    default void settingsStyle(AbstractButton button, GuiGraphicsExtractor graphics, CallbackInfo ci) {}
}
