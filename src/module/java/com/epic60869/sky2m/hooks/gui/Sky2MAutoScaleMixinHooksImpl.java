package com.epic60869.sky2m.hooks.gui;

import com.epic60869.sky2m.core.hook.gui.Sky2MAutoScaleMixinHooks;
import com.epic60869.sky2m.features.core.Sky2MAutoScale;

public final class Sky2MAutoScaleMixinHooksImpl implements Sky2MAutoScaleMixinHooks {
    @Override
    public int autoScale(int scale) {
        return Sky2MAutoScale.adjust(scale);
    }
}
