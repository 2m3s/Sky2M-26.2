package com.epic60869.sky2m.mixin.chat;

import com.epic60869.sky2m.core.hook.chat.Sky2MSearchSignMixinHooks;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Bazaar and Auction House search: Hypixel's search sign opens Sky2M's search box instead, and the sign is sent
 * with what you picked (over its first two lines, like Skyblocker). Hooked before the sign screen exists, because closing a sign screen sends the sign.
 */
@Mixin(LocalPlayer.class)
public abstract class Sky2MSearchSignMixin {
    @Inject(method = "openTextEdit", at = @At("HEAD"), cancellable = true)
    private void sky2m$searchOverlay(SignBlockEntity sign, boolean front, CallbackInfo ci) {
        Sky2MSearchSignMixinHooks.SLOT.get().searchOverlay(sign, front, ci);
    }
}
