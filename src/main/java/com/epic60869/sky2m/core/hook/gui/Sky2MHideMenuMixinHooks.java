package com.epic60869.sky2m.core.hook.gui;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public interface Sky2MHideMenuMixinHooks {
    HookSlot<Sky2MHideMenuMixinHooks> SLOT = HookSlot.of(new Sky2MHideMenuMixinHooks() {});

    /** Before a menu draws; cancel to draw none of it. */
    default void hideMenu(AbstractContainerScreen<?> screen, GuiGraphicsExtractor graphics, CallbackInfo ci) {}
}
