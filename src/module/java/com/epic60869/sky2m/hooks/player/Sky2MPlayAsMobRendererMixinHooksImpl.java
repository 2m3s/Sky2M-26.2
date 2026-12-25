package com.epic60869.sky2m.hooks.player;

import com.epic60869.sky2m.core.hook.player.Sky2MPlayAsMobRendererMixinHooks;
import com.epic60869.sky2m.features.misc.playasmob.CustomModels;
import com.epic60869.sky2m.features.misc.playasmob.PlayAsMobRender;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public final class Sky2MPlayAsMobRendererMixinHooksImpl implements Sky2MPlayAsMobRendererMixinHooks {
    @Override
    public void mobSize(LivingEntityRenderState state, PoseStack pose) {
        PlayAsMobRender.applySize(state, pose);
    }

    @Override
    public boolean customModel(SubmitNodeCollector collector, Object state, PoseStack pose, int light, int overlay) {
        PlayAsMobRender.Drawn custom = PlayAsMobRender.modelFor(state);
        if (custom == null) return true;
        try {
            CustomModels.draw(custom.model(), custom.placement(), (AvatarRenderState) state, pose, collector, light, overlay);
            return false;
        } catch (Throwable t) {
            return true;
        }
    }

    @Override
    public boolean hideLayers(EntityRenderState state) {
        return PlayAsMobRender.modelFor(state) == null;
    }
}
