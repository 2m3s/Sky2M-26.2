package com.epic60869.sky2m.mixin.player;

import com.epic60869.sky2m.core.hook.player.Sky2MWorldNickMixinHooks;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Nicknames in every entity nametag, including Hypixel's armor-stand name lines above players. */
@Mixin(EntityRenderer.class)
public abstract class Sky2MWorldNickMixin {
    @ModifyReturnValue(method = "getNameTag", at = @At("RETURN"))
    private Component sky2m$nickNameTag(Component original) {
        return Sky2MWorldNickMixinHooks.SLOT.get().nickNameTag(original);
    }
}
