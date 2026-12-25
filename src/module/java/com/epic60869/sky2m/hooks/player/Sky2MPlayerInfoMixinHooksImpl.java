package com.epic60869.sky2m.hooks.player;

import com.epic60869.sky2m.core.hook.player.Sky2MPlayerInfoMixinHooks;
import com.epic60869.sky2m.features.misc.nick.Sky2MNick;
import com.mojang.authlib.GameProfile;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public final class Sky2MPlayerInfoMixinHooksImpl implements Sky2MPlayerInfoMixinHooks {
    @Override
    public void nickInTab(GameProfile profile, CallbackInfoReturnable<Component> cir) {
        Component original = cir.getReturnValue();
        if (original == null || profile == null) return;
        Component replacement = Sky2MNick.tabDisplayName(original, profile.id(), profile.name());
        if (replacement != null && replacement != original) cir.setReturnValue(replacement);
    }
}
