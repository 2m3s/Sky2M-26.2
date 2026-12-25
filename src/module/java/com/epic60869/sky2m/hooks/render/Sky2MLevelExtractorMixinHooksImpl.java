package com.epic60869.sky2m.hooks.render;

import com.epic60869.sky2m.core.hook.render.Sky2MLevelExtractorMixinHooks;
import com.epic60869.sky2m.features.core.Sky2MWorldRender;

public final class Sky2MLevelExtractorMixinHooksImpl implements Sky2MLevelExtractorMixinHooks {
    @Override
    public void renderFrame() {
        Sky2MWorldRender.renderFrame();
    }
}
