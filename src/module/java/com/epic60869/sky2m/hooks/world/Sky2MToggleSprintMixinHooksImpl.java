package com.epic60869.sky2m.hooks.world;

import com.epic60869.sky2m.core.hook.world.Sky2MToggleSprintMixinHooks;
import com.epic60869.sky2m.features.misc.system.ToggleSprint;

public final class Sky2MToggleSprintMixinHooksImpl implements Sky2MToggleSprintMixinHooks {
    @Override
    public boolean toggleSprint(boolean original) {
        return original || ToggleSprint.active();
    }
}
