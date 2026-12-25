package com.epic60869.sky2m.hooks.player;

import com.epic60869.sky2m.core.hook.player.Sky2MPlayerTabOverlayMixinHooks;
import com.epic60869.sky2m.features.misc.nick.Sky2MNick;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public final class Sky2MPlayerTabOverlayMixinHooksImpl implements Sky2MPlayerTabOverlayMixinHooks {
    @Override
    public void replaceTabName(PlayerInfo info, CallbackInfoReturnable<Component> cir) {
        GameProfile profile = info.getProfile();
        if (profile == null) return;

        Component original = cir.getReturnValue();
        Component replacement = Sky2MNick.tabDisplayName(original, profile.id(), profile.name());
        // getString() intentionally ignores colour/style. A nickname can keep
        // the same text while changing its colour, so never use plain text as
        // the test for whether the replacement should be applied.
        if (replacement != null && replacement != original) {
            cir.setReturnValue(replacement);
        }
    }
}
