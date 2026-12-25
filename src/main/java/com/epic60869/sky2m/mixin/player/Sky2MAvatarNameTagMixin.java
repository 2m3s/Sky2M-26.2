package com.epic60869.sky2m.mixin.player;

import com.epic60869.sky2m.core.hook.player.Sky2MAvatarNameTagMixinHooks;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Nicknames above players' heads, with their colour and font: players' name tags are filled in by AvatarRenderer, so
 * the nick is put into its render state once it's done (the same hook NoammAddons uses for its name tag badges).
 */
@Mixin(AvatarRenderer.class)
public abstract class Sky2MAvatarNameTagMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("TAIL"))
    private void sky2m$nickNameTag(Avatar entity, AvatarRenderState state, float partialTick, CallbackInfo ci) {
        Sky2MAvatarNameTagMixinHooks.SLOT.get().nickNameTag(entity, state);
    }
}
