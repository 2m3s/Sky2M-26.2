package com.epic60869.sky2m.core.hook.commandkeys;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.server.WorldStem;

public interface MinecraftMixinHooks {
    HookSlot<MinecraftMixinHooks> SLOT = HookSlot.of(new MinecraftMixinHooks() {});

    /** A singleplayer world is loading (singleplayer profile switching). */
    default void onWorldLoad(WorldStem worldStem) {}
}
