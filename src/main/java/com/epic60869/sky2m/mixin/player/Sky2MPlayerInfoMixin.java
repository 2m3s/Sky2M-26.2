package com.epic60869.sky2m.mixin.player;

import com.epic60869.sky2m.core.hook.player.Sky2MPlayerInfoMixinHooks;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Nicknames (with their colour and font) in every tab list: vanilla's and the ones other mods draw (SkyHanni,
 * Skyblocker), which read the name straight from here. Sky2M's own tab parsing reads the raw name through
 * Compat.rawTabName (via Sky2MPlayerInfoAccessor).
 */
@Mixin(PlayerInfo.class)
public abstract class Sky2MPlayerInfoMixin {
    @Shadow
    public abstract GameProfile getProfile();

    @Inject(method = "getTabListDisplayName", at = @At("RETURN"), cancellable = true)
    private void sky2m$nickInTab(CallbackInfoReturnable<Component> cir) {
        Sky2MPlayerInfoMixinHooks.SLOT.get().nickInTab(getProfile(), cir);
    }
}
