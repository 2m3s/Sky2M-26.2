package com.epic60869.sky2m.hooks.items;

import com.epic60869.sky2m.core.hook.items.*;

/** Puts the item mixins' feature code in their hook slots. */
public final class ItemsHookInstaller {
    private ItemsHookInstaller() {}

    public static void install() {
        Sky2MDataComponentHolderMixinHooks.SLOT.set(new Sky2MDataComponentHolderMixinHooksImpl());
        Sky2MDyedItemColorMixinHooks.SLOT.set(new Sky2MDyedItemColorMixinHooksImpl());
        Sky2MHeldItemMiningMixinHooks.SLOT.set(new Sky2MHeldItemMiningMixinHooksImpl());
        Sky2MHeldItemMixinHooks.SLOT.set(new Sky2MHeldItemMixinHooksImpl());
        Sky2MHeldItemTextureMixinHooks.SLOT.set(new Sky2MHeldItemTextureMixinHooksImpl());
        Sky2MItemCooldownMixinHooks.SLOT.set(new Sky2MItemCooldownMixinHooksImpl());
        Sky2MItemDrawBackgroundMixinHooks.SLOT.set(new Sky2MItemDrawBackgroundMixinHooksImpl());
        Sky2MItemHighlightMixinHooks.SLOT.set(new Sky2MItemHighlightMixinHooksImpl());
        Sky2MItemStackMixinHooks.SLOT.set(new Sky2MItemStackMixinHooksImpl());
        Sky2MSwingSpeedMixinHooks.SLOT.set(new Sky2MSwingSpeedMixinHooksImpl());
    }
}
