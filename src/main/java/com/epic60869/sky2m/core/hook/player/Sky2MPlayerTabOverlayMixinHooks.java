package com.epic60869.sky2m.core.hook.player;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public interface Sky2MPlayerTabOverlayMixinHooks {
    HookSlot<Sky2MPlayerTabOverlayMixinHooks> SLOT = HookSlot.of(new Sky2MPlayerTabOverlayMixinHooks() {});

    default void replaceTabName(PlayerInfo info, CallbackInfoReturnable<Component> cir) {}
}
