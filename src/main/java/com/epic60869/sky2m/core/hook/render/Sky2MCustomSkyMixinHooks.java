package com.epic60869.sky2m.core.hook.render;

import com.epic60869.sky2m.core.hook.HookSlot;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.vertex.PoseStack;

/** Custom Skies (Sky2MCustomSkyMixin). */
public interface Sky2MCustomSkyMixinHooks {
    HookSlot<Sky2MCustomSkyMixinHooks> SLOT = HookSlot.of(new Sky2MCustomSkyMixinHooks() {});

    default void customSky(RenderTarget renderTarget, PoseStack pose, float sunAngle) {}
}
