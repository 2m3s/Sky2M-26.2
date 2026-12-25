// Moved out of the CommandKeys mixins (Copyright 2026 TerminalMC, Apache-2.0; modified for Sky2M).
package com.epic60869.sky2m.hooks.commandkeys;

import com.epic60869.sky2m.commandkeys.CommandKeys;
import com.epic60869.sky2m.commandkeys.config.Config;
import com.epic60869.sky2m.core.hook.commandkeys.MinecraftMixinHooks;
import net.minecraft.server.WorldStem;

public class MinecraftMixinHooksImpl implements MinecraftMixinHooks {
    /** Automatic profile switching for singleplayer. */
    @Override
    public void onWorldLoad(WorldStem worldStem) {
        String world = worldStem.worldDataAndGenSettings().data().getLevelName();
        Config.get().activateSpProfile(world);
        CommandKeys.lastConnection = world;
    }
}
