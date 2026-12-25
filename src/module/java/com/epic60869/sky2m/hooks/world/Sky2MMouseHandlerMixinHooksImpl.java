package com.epic60869.sky2m.hooks.world;

import com.epic60869.sky2m.core.hook.world.Sky2MMouseHandlerMixinHooks;
import com.epic60869.sky2m.input.Sky2MMouseLock;

public final class Sky2MMouseHandlerMixinHooksImpl implements Sky2MMouseHandlerMixinHooks {
    @Override
    public boolean mouseLock() {
        return !Sky2MMouseLock.isLocked();
    }
}
