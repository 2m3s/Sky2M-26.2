package com.epic60869.sky2m.core.hook.player;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Display;

public interface Sky2MTextDisplayNickMixinHooks {
    HookSlot<Sky2MTextDisplayNickMixinHooks> SLOT = HookSlot.of(new Sky2MTextDisplayNickMixinHooks() {});

    default Component nickText(Display.TextDisplay self, Component original) {
        return original;
    }
}
