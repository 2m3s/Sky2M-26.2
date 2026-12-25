package com.epic60869.sky2m.hooks.render;

import com.epic60869.sky2m.core.hook.render.Sky2MCustomSkyMixinHooks;
import com.epic60869.sky2m.features.misc.visual.CustomSky;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.vertex.PoseStack;

public final class Sky2MCustomSkyMixinHooksImpl implements Sky2MCustomSkyMixinHooks {
    @Override
    public void customSky(RenderTarget renderTarget, PoseStack pose, float sunAngle) {
        CustomSky.render(renderTarget, pose, sunAngle);
    }
}
