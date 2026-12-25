package com.epic60869.sky2m.hooks.gui;

import com.epic60869.sky2m.core.hook.gui.Sky2MBeforeContainerTooltipMixinHooks;
import com.epic60869.sky2m.features.misc.items.SackDisplay;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

public final class Sky2MBeforeContainerTooltipMixinHooksImpl implements Sky2MBeforeContainerTooltipMixinHooks {
    @Override
    public void beforeTooltip(GuiGraphicsExtractor graphics, AbstractContainerScreen<?> screen) {
        SackDisplay.beforeTooltip(graphics, screen);
    }
}
