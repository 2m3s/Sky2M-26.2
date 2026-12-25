package com.epic60869.sky2m.core.hook.player;

import com.epic60869.sky2m.core.hook.HookSlot;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public interface Sky2MPlayAsMobRendererMixinHooks {
    HookSlot<Sky2MPlayAsMobRendererMixinHooks> SLOT = HookSlot.of(new Sky2MPlayAsMobRendererMixinHooks() {});

    default void mobSize(LivingEntityRenderState state, PoseStack pose) {}

    /** true = vanilla submits the model. */
    default boolean customModel(SubmitNodeCollector collector, Object state, PoseStack pose, int light, int overlay) {
        return true;
    }

    /** true = vanilla submits the layer. */
    default boolean hideLayers(EntityRenderState state) {
        return true;
    }
}
