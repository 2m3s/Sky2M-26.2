package com.epic60869.sky2m.hooks.gui;

import com.epic60869.sky2m.config.Sky2MConfig;
import com.epic60869.sky2m.core.hook.gui.Sky2MEffectsInInventoryMixinHooks;

public final class Sky2MEffectsInInventoryMixinHooksImpl implements Sky2MEffectsInInventoryMixinHooks {
    @Override
    public boolean hideStatusEffects() {
        Sky2MConfig c = Sky2MConfig.current();
        return c != null && c.misc.hideStatusEffects;
    }
}
