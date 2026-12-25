package com.epic60869.sky2m.core.hook.commandkeys;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.multiplayer.resolver.ServerAddress;

public interface ConnectScreenMixinHooks {
    HookSlot<ConnectScreenMixinHooks> SLOT = HookSlot.of(new ConnectScreenMixinHooks() {});

    /** Connecting to a server (multiplayer profile switching). */
    default void onConnect(ServerAddress address) {}
}
