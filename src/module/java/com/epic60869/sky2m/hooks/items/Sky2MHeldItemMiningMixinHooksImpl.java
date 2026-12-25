package com.epic60869.sky2m.hooks.items;

import com.epic60869.sky2m.core.hook.items.Sky2MHeldItemMiningMixinHooks;
import com.epic60869.sky2m.features.helditem.HeldItemTextures;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.ItemStack;

public final class Sky2MHeldItemMiningMixinHooksImpl implements Sky2MHeldItemMiningMixinHooks {
    @Override
    public boolean sameDestroyTarget(ItemStack current, ItemStack previous, Operation<Boolean> original) {
        if (original.call(current, previous)) return true;
        try {
            return HeldItemTextures.shouldPreserveUpdate(previous, current);
        } catch (Throwable e) {
            return false;
        }
    }
}
