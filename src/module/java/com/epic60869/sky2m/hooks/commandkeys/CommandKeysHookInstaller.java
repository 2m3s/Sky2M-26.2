package com.epic60869.sky2m.hooks.commandkeys;

import com.epic60869.sky2m.core.hook.commandkeys.ConnectScreenMixinHooks;
import com.epic60869.sky2m.core.hook.commandkeys.KeyboardHandlerMixinHooks;
import com.epic60869.sky2m.core.hook.commandkeys.MinecraftMixinHooks;
import com.epic60869.sky2m.core.hook.commandkeys.MouseHandlerMixinHooks;
import com.epic60869.sky2m.core.hook.commandkeys.MultiLineEditBoxMixinHooks;

/** Puts the CommandKeys feature code into the {@code commandkeys} mixins' hook slots. */
public final class CommandKeysHookInstaller {
    private CommandKeysHookInstaller() {}

    public static void install() {
        MultiLineEditBoxMixinHooks.SLOT.set(new MultiLineEditBoxMixinHooksImpl());
        KeyboardHandlerMixinHooks.SLOT.set(new KeyboardHandlerMixinHooksImpl());
        MouseHandlerMixinHooks.SLOT.set(new MouseHandlerMixinHooksImpl());
        ConnectScreenMixinHooks.SLOT.set(new ConnectScreenMixinHooksImpl());
        MinecraftMixinHooks.SLOT.set(new MinecraftMixinHooksImpl());
    }
}
