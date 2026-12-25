package com.epic60869.sky2m.core.hook.player;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.network.chat.Component;

public interface Sky2MWorldNickMixinHooks {
    HookSlot<Sky2MWorldNickMixinHooks> SLOT = HookSlot.of(new Sky2MWorldNickMixinHooks() {});

    default Component nickNameTag(Component original) {
        return original;
    }
}
