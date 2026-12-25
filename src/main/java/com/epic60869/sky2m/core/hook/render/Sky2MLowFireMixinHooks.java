package com.epic60869.sky2m.core.hook.render;

import com.epic60869.sky2m.core.hook.HookSlot;
import com.mojang.blaze3d.vertex.PoseStack;

/** Visual Tweaks > Low Fire (Sky2MLowFireMixin). */
public interface Sky2MLowFireMixinHooks {
    HookSlot<Sky2MLowFireMixinHooks> SLOT = HookSlot.of(new Sky2MLowFireMixinHooks() {});

    /** Pushes and lowers the pose when Low Fire is on; returns whether it pushed (the mixin pops at the end). */
    default boolean lowerFire(PoseStack poseStack) {
        return false;
    }
}
