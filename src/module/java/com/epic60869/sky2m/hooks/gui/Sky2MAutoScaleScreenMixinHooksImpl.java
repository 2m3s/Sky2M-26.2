package com.epic60869.sky2m.hooks.gui;

import com.epic60869.sky2m.core.hook.gui.Sky2MAutoScaleScreenMixinHooks;
import com.epic60869.sky2m.features.core.Sky2MAutoScale;
import net.minecraft.client.gui.screens.Screen;

public final class Sky2MAutoScaleScreenMixinHooksImpl implements Sky2MAutoScaleScreenMixinHooks {
    @Override
    public void beforeScreen(Screen screen) {
        Sky2MAutoScale.beforeScreen(screen);
    }
}
