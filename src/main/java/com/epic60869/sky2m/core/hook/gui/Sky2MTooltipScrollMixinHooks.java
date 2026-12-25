package com.epic60869.sky2m.core.hook.gui;

import com.epic60869.sky2m.core.hook.HookSlot;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.screens.Screen;

public interface Sky2MTooltipScrollMixinHooks {
    HookSlot<Sky2MTooltipScrollMixinHooks> SLOT = HookSlot.of(new Sky2MTooltipScrollMixinHooks() {});

    /** The mouse wheel over a screen. */
    default boolean mouseScrolled(Screen screen, double mouseX, double mouseY, double horizontal, double vertical, Operation<Boolean> original) {
        return original.call(screen, mouseX, mouseY, horizontal, vertical);
    }
}
