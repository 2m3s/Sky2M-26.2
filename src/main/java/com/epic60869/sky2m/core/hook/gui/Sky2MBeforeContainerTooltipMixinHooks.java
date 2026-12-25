package com.epic60869.sky2m.core.hook.gui;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

public interface Sky2MBeforeContainerTooltipMixinHooks {
    HookSlot<Sky2MBeforeContainerTooltipMixinHooks> SLOT = HookSlot.of(new Sky2MBeforeContainerTooltipMixinHooks() {});

    /** Just before a menu draws the hovered item's tooltip. */
    default void beforeTooltip(GuiGraphicsExtractor graphics, AbstractContainerScreen<?> screen) {}
}
