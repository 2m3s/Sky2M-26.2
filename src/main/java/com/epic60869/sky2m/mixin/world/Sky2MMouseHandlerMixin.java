package com.epic60869.sky2m.mixin.world;

import com.epic60869.sky2m.core.hook.world.Sky2MMouseHandlerMixinHooks;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Inventory > Mouse > Mouse Lock: skips turning the camera while locked. The mouse movement is still used up, so the camera
 * doesn't jump when the lock ends. Wrapping the turn (instead of replacing the sensitivity) works alongside other
 * mods that change mouse handling.
 */
@Mixin(MouseHandler.class)
public class Sky2MMouseHandlerMixin {
    @WrapWithCondition(method = "turnPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
    private boolean sky2m$mouseLock(LocalPlayer player, double yaw, double pitch) {
        return Sky2MMouseHandlerMixinHooks.SLOT.get().mouseLock();
    }
}
