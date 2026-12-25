package com.epic60869.sky2m.core.hook.render;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Hit Colour filters: entities filtered out keep the vanilla red flash (Sky2MHitColourRendererMixin). */
public interface Sky2MHitColourRendererMixinHooks {
    HookSlot<Sky2MHitColourRendererMixinHooks> SLOT = HookSlot.of(new Sky2MHitColourRendererMixinHooks() {});

    default void hitColourFilter(LivingEntity entity, LivingEntityRenderState state) {}

    default void hitColourCoords(LivingEntityRenderState state, float whiteOverlayProgress, CallbackInfoReturnable<Integer> cir) {}
}
