package com.epic60869.sky2m.core.hook.gui;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

public interface Sky2MQuickNavMixinHooks {
    HookSlot<Sky2MQuickNavMixinHooks> SLOT = HookSlot.of(new Sky2MQuickNavMixinHooks() {});

    /** During the screen's background, before the menu's own background. */
    default void renderUnselected(Screen screen, GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {}

    /** Right after the screen's background. */
    default void renderSelected(Screen screen, GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {}
}
