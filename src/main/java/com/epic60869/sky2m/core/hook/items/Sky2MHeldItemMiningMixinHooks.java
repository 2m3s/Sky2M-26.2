package com.epic60869.sky2m.core.hook.items;

import com.epic60869.sky2m.core.hook.HookSlot;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.ItemStack;

/** Held Item Update Fix while mining (Sky2MHeldItemMiningMixin). */
public interface Sky2MHeldItemMiningMixinHooks {
    HookSlot<Sky2MHeldItemMiningMixinHooks> SLOT = HookSlot.of(new Sky2MHeldItemMiningMixinHooks() {});

    default boolean sameDestroyTarget(ItemStack current, ItemStack previous, Operation<Boolean> original) {
        return original.call(current, previous);
    }
}
