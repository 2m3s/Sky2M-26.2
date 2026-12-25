package com.epic60869.sky2m.mixin.player;

import com.epic60869.sky2m.core.hook.player.Sky2MPlayerSizeMixinHooks;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Misc > Player Size: scales your own player and/or other players, like Odin's Player Size. */
@Mixin(AvatarRenderer.class)
public abstract class Sky2MPlayerSizeMixin {
    @Inject(method = "scale(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;)V", at = @At("TAIL"))
    private void sky2m$playerSize(AvatarRenderState state, PoseStack pose, CallbackInfo ci) {
        Sky2MPlayerSizeMixinHooks.SLOT.get().playerSize(state, pose);
    }
}
