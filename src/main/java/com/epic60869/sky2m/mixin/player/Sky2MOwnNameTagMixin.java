package com.epic60869.sky2m.mixin.player;

import com.epic60869.sky2m.core.hook.player.Sky2MOwnNameTagMixinHooks;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Misc > Visual > Own Name Tag: shows your own name tag in third person, which vanilla hides because you're the camera
 * entity, and draws the stats line one name-tag line above it, the same way vanilla draws the scoreboard line under a
 * name (so it looks and scales like a real name tag).
 */
@Mixin(AvatarRenderer.class)
public abstract class Sky2MOwnNameTagMixin {
    @ModifyReturnValue(method = "shouldShowName(Lnet/minecraft/world/entity/Avatar;D)Z", at = @At("RETURN"))
    private boolean sky2m$showOwnName(boolean original, Avatar entity, double distanceSq) {
        return Sky2MOwnNameTagMixinHooks.SLOT.get().showOwnName(original, entity);
    }

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("TAIL"))
    private void sky2m$ownNameTagLine(Avatar entity, AvatarRenderState state, float partialTick, CallbackInfo ci) {
        Sky2MOwnNameTagMixinHooks.SLOT.get().ownNameTagLine(entity, state);
    }

    @Inject(method = "submitNameDisplay(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At("TAIL"))
    private void sky2m$submitOwnNameTagLine(AvatarRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera, CallbackInfo ci) {
        Sky2MOwnNameTagMixinHooks.SLOT.get().submitOwnNameTagLine(state, poseStack, collector, camera);
    }
}
