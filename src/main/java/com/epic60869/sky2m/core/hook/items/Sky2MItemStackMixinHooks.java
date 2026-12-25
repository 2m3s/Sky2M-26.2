package com.epic60869.sky2m.core.hook.items;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Custom item names (Sky2MItemStackMixin). */
public interface Sky2MItemStackMixinHooks {
    HookSlot<Sky2MItemStackMixinHooks> SLOT = HookSlot.of(new Sky2MItemStackMixinHooks() {});

    default Component customItemNames(ItemStack stack, Component original) {
        return original;
    }
}
