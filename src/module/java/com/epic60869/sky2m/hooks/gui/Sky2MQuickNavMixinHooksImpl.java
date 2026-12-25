package com.epic60869.sky2m.hooks.gui;

import com.epic60869.sky2m.core.hook.gui.Sky2MQuickNavMixinHooks;
import com.epic60869.sky2m.features.misc.items.InventoryButtons;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

public final class Sky2MQuickNavMixinHooksImpl implements Sky2MQuickNavMixinHooks {
    @Override
    public void renderUnselected(Screen screen, GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        InventoryButtons.renderUnselected(screen, graphics, mouseX, mouseY, a);
    }

    @Override
    public void renderSelected(Screen screen, GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        InventoryButtons.renderSelected(screen, graphics, mouseX, mouseY, a);
    }
}
