package com.epic60869.sky2m.hooks.gui;

import com.epic60869.sky2m.core.hook.gui.Sky2MTooltipScrollMixinHooks;
import com.epic60869.sky2m.features.misc.storage.StorageOverlay;
import com.epic60869.sky2m.features.misc.system.ScrollableTooltips;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.screens.Screen;

public final class Sky2MTooltipScrollMixinHooksImpl implements Sky2MTooltipScrollMixinHooks {
    @Override
    public boolean mouseScrolled(Screen screen, double mouseX, double mouseY, double horizontal, double vertical, Operation<Boolean> original) {
        return ScrollableTooltips.onMouseScroll(horizontal, vertical, () -> {
            if (StorageOverlay.isOverlayScreen(screen) && screen.mouseScrolled(mouseX, mouseY, horizontal, vertical)) return true;
            return original.call(screen, mouseX, mouseY, horizontal, vertical);
        });
    }
}
