package com.epic60869.sky2m.mixin.render;

import com.epic60869.sky2m.core.hook.render.Sky2MLowFireMixinHooks;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Misc > Visual Tweaks > Low Fire: lowers the burning overlay. The collector copies the pose, so pop at the end is safe. */
@Mixin(ScreenEffectRenderer.class)
public abstract class Sky2MLowFireMixin {
    private static boolean sky2m$pushed;

    @Inject(method = "submitFire", at = @At("HEAD"))
    private static void sky2m$lowerFire(PoseStack poseStack, SubmitNodeCollector collector, TextureAtlasSprite sprite, CallbackInfo ci) {
        sky2m$pushed = Sky2MLowFireMixinHooks.SLOT.get().lowerFire(poseStack);
    }

    @Inject(method = "submitFire", at = @At("TAIL"))
    private static void sky2m$restoreFire(PoseStack poseStack, SubmitNodeCollector collector, TextureAtlasSprite sprite, CallbackInfo ci) {
        if (sky2m$pushed) poseStack.popPose();
        sky2m$pushed = false;
    }
}
