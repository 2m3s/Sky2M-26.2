package com.epic60869.sky2m.hooks.world;

import com.epic60869.sky2m.config.Sky2MConfig;
import com.epic60869.sky2m.core.hook.world.Sky2MHideBlockBreakParticlesMixinHooks;

public final class Sky2MHideBlockBreakParticlesMixinHooksImpl implements Sky2MHideBlockBreakParticlesMixinHooks {
    @Override
    public boolean hide() {
        Sky2MConfig config = Sky2MConfig.current();
        return config != null && config.misc.visualTweaks.hideBlockBreakParticles;
    }
}
