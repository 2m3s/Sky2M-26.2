package com.epic60869.sky2m.hooks.gui;

import com.epic60869.sky2m.core.hook.gui.Sky2MLeapMenuBackgroundMixinHooks;
import com.epic60869.sky2m.features.dungeons.LeapMenu;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;

public final class Sky2MLeapMenuBackgroundMixinHooksImpl implements Sky2MLeapMenuBackgroundMixinHooks {
    @Override
    public boolean leapMenuActive(ContainerScreen screen) {
        return LeapMenu.isActive(screen);
    }
}
