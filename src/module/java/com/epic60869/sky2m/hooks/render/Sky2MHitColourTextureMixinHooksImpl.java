package com.epic60869.sky2m.hooks.render;

import com.epic60869.sky2m.core.hook.render.Sky2MHitColourTextureMixinHooks;
import com.epic60869.sky2m.features.misc.visual.HitColour;
import net.minecraft.client.renderer.texture.DynamicTexture;

public final class Sky2MHitColourTextureMixinHooksImpl implements Sky2MHitColourTextureMixinHooks {
    @Override
    public void init(DynamicTexture texture) {
        HitColour.init(texture);
    }
}
