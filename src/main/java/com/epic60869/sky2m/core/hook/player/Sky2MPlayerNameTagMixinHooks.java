package com.epic60869.sky2m.core.hook.player;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

public interface Sky2MPlayerNameTagMixinHooks {
    HookSlot<Sky2MPlayerNameTagMixinHooks> SLOT = HookSlot.of(new Sky2MPlayerNameTagMixinHooks() {});

    default Component nickNameTag(Player self, Component original) {
        return original;
    }
}
