package com.epic60869.sky2m.hooks.world;

import com.epic60869.sky2m.config.Sky2MConfig;
import com.epic60869.sky2m.core.hook.world.Sky2MHideExplosionsMixinHooks;

public final class Sky2MHideExplosionsMixinHooksImpl implements Sky2MHideExplosionsMixinHooks {
    @Override
    public boolean hide() {
        Sky2MConfig config = Sky2MConfig.current();
        return config != null && config.misc.visualTweaks.hideExplosions;
    }
}
