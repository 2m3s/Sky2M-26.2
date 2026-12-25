package com.epic60869.sky2m.core.hook.gui;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.network.chat.Component;

public interface Sky2MBossBarMixinHooks {
    HookSlot<Sky2MBossBarMixinHooks> SLOT = HookSlot.of(new Sky2MBossBarMixinHooks() {});

    /** The name drawn on a boss bar. */
    default Component barName(Component name, LerpingBossEvent event) {
        return name;
    }
}
