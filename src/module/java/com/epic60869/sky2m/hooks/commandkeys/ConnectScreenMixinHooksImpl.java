// Moved out of the CommandKeys mixins (Copyright 2026 TerminalMC, Apache-2.0; modified for Sky2M).
package com.epic60869.sky2m.hooks.commandkeys;

import com.epic60869.sky2m.commandkeys.CommandKeys;
import com.epic60869.sky2m.commandkeys.config.Config;
import com.epic60869.sky2m.core.hook.commandkeys.ConnectScreenMixinHooks;
import net.minecraft.client.multiplayer.resolver.ServerAddress;

public class ConnectScreenMixinHooksImpl implements ConnectScreenMixinHooks {
    /** Automatic profile switching for multiplayer. */
    @Override
    public void onConnect(ServerAddress address) {
        String server = address.getHost();
        Config.get().activateMpProfile(server);
        CommandKeys.lastConnection = server;
    }
}
