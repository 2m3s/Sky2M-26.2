package com.epic60869.sky2m.core.hook.player;

import com.epic60869.sky2m.core.hook.HookSlot;
import com.mojang.authlib.GameProfile;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public interface Sky2MPlayerInfoMixinHooks {
    HookSlot<Sky2MPlayerInfoMixinHooks> SLOT = HookSlot.of(new Sky2MPlayerInfoMixinHooks() {});

    default void nickInTab(GameProfile profile, CallbackInfoReturnable<Component> cir) {}
}
