package com.epic60869.sky2m.hooks.gui;

import com.epic60869.sky2m.core.hook.gui.Sky2MStorageOverlayBackgroundMixinHooks;
import com.epic60869.sky2m.features.dungeons.CaseOpening;
import com.epic60869.sky2m.features.dungeons.OdinTerminals;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;

public final class Sky2MStorageOverlayBackgroundMixinHooksImpl implements Sky2MStorageOverlayBackgroundMixinHooks {
    @Override
    public boolean hideBackground(ContainerScreen screen) {
        return CaseOpening.hidesMenu(screen) || OdinTerminals.hidesMenu(screen);
    }
}
