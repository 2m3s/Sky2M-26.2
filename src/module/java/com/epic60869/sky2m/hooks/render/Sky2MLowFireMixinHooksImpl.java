package com.epic60869.sky2m.hooks.render;

import com.epic60869.sky2m.config.Sky2MConfig;
import com.epic60869.sky2m.core.hook.render.Sky2MLowFireMixinHooks;
import com.mojang.blaze3d.vertex.PoseStack;

/** Misc > Visual Tweaks > Low Fire: lowers the burning overlay. */
public final class Sky2MLowFireMixinHooksImpl implements Sky2MLowFireMixinHooks {
    @Override
    public boolean lowerFire(PoseStack poseStack) {
        Sky2MConfig config = Sky2MConfig.current();
        if (config == null || !config.misc.visualTweaks.lowFire) return false;
        poseStack.pushPose();
        poseStack.translate(0f, -config.misc.visualTweaks.fireOffset, 0f);
        return true;
    }
}
