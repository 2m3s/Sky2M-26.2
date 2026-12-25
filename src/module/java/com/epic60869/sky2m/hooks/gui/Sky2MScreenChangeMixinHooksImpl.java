package com.epic60869.sky2m.hooks.gui;

import com.epic60869.sky2m.core.hook.gui.Sky2MScreenChangeMixinHooks;
import com.epic60869.sky2m.features.misc.storage.StorageOverlay;
import net.minecraft.client.gui.screens.Screen;

public final class Sky2MScreenChangeMixinHooksImpl implements Sky2MScreenChangeMixinHooks {
    @Override
    public Screen onScreenChange(Screen oldScreen, Screen newScreen) {
        return StorageOverlay.onScreenChange(oldScreen, newScreen);
    }
}
