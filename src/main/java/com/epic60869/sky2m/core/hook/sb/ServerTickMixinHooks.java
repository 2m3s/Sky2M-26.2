package com.epic60869.sky2m.core.hook.sb;

import com.epic60869.sky2m.core.hook.HookSlot;

public interface ServerTickMixinHooks {
    HookSlot<ServerTickMixinHooks> SLOT = HookSlot.of(new ServerTickMixinHooks() {});

    /** A new server tick (Hypixel's per-tick ping packet with a new id). */
    default void onServerTick() {}
}
