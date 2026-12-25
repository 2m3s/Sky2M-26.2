package com.epic60869.sky2m.hooks.items;

import com.epic60869.sky2m.core.hook.items.Sky2MItemStackMixinHooks;
import com.epic60869.sky2m.custom.CustomConfigManager;
import com.epic60869.sky2m.custom.util.Compat;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Custom item names, as in Skyblocker's ItemStackMixin (LGPL-3.0). */
public final class Sky2MItemStackMixinHooksImpl implements Sky2MItemStackMixinHooks {
    @Override
    public Component customItemNames(ItemStack stack, Component original) {
        if (Compat.isOnSkyblock() && !Compat.bypassCustomNames) {
            // getHoverName is asked for all the time (every slot, tooltip and tick feature): nothing renamed, no lookup.
            var names = CustomConfigManager.get().general.customItemNames;
            Component custom = names.isEmpty() ? null : names.get(Compat.uuid(stack));
            return custom != null ? custom : original;
        }

        return original;
    }
}
