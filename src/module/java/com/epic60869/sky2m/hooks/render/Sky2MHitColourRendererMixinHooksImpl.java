package com.epic60869.sky2m.hooks.render;

import com.epic60869.sky2m.core.hook.render.Sky2MHitColourRendererMixinHooks;
import com.epic60869.sky2m.features.misc.visual.HitColour;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Misc > Visual > Hit Colour: entities filtered out (players/mobs/only your hits) sample the still-red overlay row
 * instead of the recoloured one, so they keep the vanilla red flash.
 */
public final class Sky2MHitColourRendererMixinHooksImpl implements Sky2MHitColourRendererMixinHooks {
    @Override
    public void hitColourFilter(LivingEntity entity, LivingEntityRenderState state) {
        state.setData(HitColour.KEEP_VANILLA, state.hasRedOverlay && HitColour.keepVanilla(entity) ? Boolean.TRUE : null);
    }

    @Override
    public void hitColourCoords(LivingEntityRenderState state, float whiteOverlayProgress, CallbackInfoReturnable<Integer> cir) {
        if (state.hasRedOverlay && Boolean.TRUE.equals(state.getData(HitColour.KEEP_VANILLA))) {
            cir.setReturnValue(OverlayTexture.pack(OverlayTexture.u(whiteOverlayProgress), HitColour.VANILLA_RED_V));
        }
    }
}
